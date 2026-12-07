package fr.neatmonster.nocheatplus.config;

import static org.junit.Assert.assertEquals;

import java.util.List;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.Test;

public class TestDefaultComments {

    @Test
    public void testMissingValuesAndCommentsAreAddedWithoutTouchingTheAdmins() throws Exception {
        final ConfigFile defaults = new ConfigFile();
        defaults.set("checks.reach.blockside", true, 1, "new option\nsecond line");
        defaults.set("checks.reach.leniency", 0.2, 1, "default comment");
        defaults.set("checks.reach.active", true, 1, "active comment");
        defaults.set("checks.other", 1, 1);

        final ConfigFile config = new ConfigFile();
        config.setDefaults(defaults);
        config.options().copyDefaults(true);
        config.loadFromString("checks:\n  reach:\n    # admin note\n    leniency: 0.5\n    active: false\n");

        ConfigManager.addDefaultComments(defaults, config);
        final YamlConfiguration saved = new YamlConfiguration();
        saved.loadFromString(config.saveToString());

        // New option: default value and comment.
        assertEquals(true, saved.getBoolean("checks.reach.blockside"));
        assertEquals(List.of("new option", "second line"), saved.getComments("checks.reach.blockside"));
        // Admin value and comment stay.
        assertEquals(0.5, saved.getDouble("checks.reach.leniency"), 0.0);
        assertEquals(List.of("admin note"), saved.getComments("checks.reach.leniency"));
        // Admin value stays, missing comment is added.
        assertEquals(false, saved.getBoolean("checks.reach.active"));
        assertEquals(List.of("active comment"), saved.getComments("checks.reach.active"));
        // Defaults without a comment are still copied.
        assertEquals(1, saved.getInt("checks.other"));
    }
}
