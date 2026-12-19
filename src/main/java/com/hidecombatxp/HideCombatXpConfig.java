package com.hidecombatxp;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;

@ConfigGroup(HideCombatXpConfig.GROUP)
public interface HideCombatXpConfig extends Config
{
	String GROUP = "hidecombatxp";

	@ConfigSection(
		name = "Skills to hide",
		description = "Choose which combat skills' XP bar and optional XP drops are hidden. Prayer is never hidden.",
		position = 10
	)
	String skillsSection = "skills";

	@ConfigItem(
		keyName = "hideXpDrops",
		name = "Hide combat XP drops",
		description = "Hide the XP drops shown on screen for the selected combat skills (Attack, Strength, Defence, Ranged, Magic, Hitpoints). Prayer and all non-combat skills are never hidden.",
		position = 0
	)
	default boolean hideXpDrops()
	{
		return false;
	}

	@ConfigItem(
		keyName = "hideXpTracker",
		name = "Hide combat XP bar & counter",
		description = "Hide the in-game XP counter and progress bar near the top of the screen while it is showing one of the selected combat skills. It reappears when the tracker switches to Prayer or a non-combat skill.",
		position = 1
	)
	default boolean hideXpTracker()
	{
		return true;
	}

	@ConfigItem(
		keyName = "hideAttack",
		name = "Attack",
		description = "Hide Attack XP drops and XP bar",
		position = 11,
		section = skillsSection
	)
	default boolean hideAttack()
	{
		return true;
	}

	@ConfigItem(
		keyName = "hideStrength",
		name = "Strength",
		description = "Hide Strength XP drops and XP bar",
		position = 12,
		section = skillsSection
	)
	default boolean hideStrength()
	{
		return true;
	}

	@ConfigItem(
		keyName = "hideDefence",
		name = "Defence",
		description = "Hide Defence XP drops and XP bar",
		position = 13,
		section = skillsSection
	)
	default boolean hideDefence()
	{
		return true;
	}

	@ConfigItem(
		keyName = "hideRanged",
		name = "Ranged",
		description = "Hide Ranged XP drops and XP bar",
		position = 14,
		section = skillsSection
	)
	default boolean hideRanged()
	{
		return true;
	}

	@ConfigItem(
		keyName = "hideMagic",
		name = "Magic",
		description = "Hide Magic XP drops and XP bar",
		position = 15,
		section = skillsSection
	)
	default boolean hideMagic()
	{
		return true;
	}

	@ConfigItem(
		keyName = "hideHitpoints",
		name = "Hitpoints",
		description = "Hide Hitpoints XP drops and XP bar",
		position = 16,
		section = skillsSection
	)
	default boolean hideHitpoints()
	{
		return true;
	}
}
