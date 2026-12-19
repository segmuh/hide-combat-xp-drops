package com.hidecombatxp;

import org.junit.Assert;
import org.junit.Test;

public class HideCombatXpConfigTest
{
	private final HideCombatXpConfig config = new HideCombatXpConfig()
	{
	};

	@Test
	public void hideXpDropsDefaultsOff()
	{
		Assert.assertFalse(config.hideXpDrops());
	}

	@Test
	public void hideXpTrackerDefaultsOn()
	{
		Assert.assertTrue(config.hideXpTracker());
	}

	@Test
	public void combatSkillTogglesDefaultOn()
	{
		Assert.assertTrue(config.hideAttack());
		Assert.assertTrue(config.hideStrength());
		Assert.assertTrue(config.hideDefence());
		Assert.assertTrue(config.hideRanged());
		Assert.assertTrue(config.hideMagic());
		Assert.assertTrue(config.hideHitpoints());
	}
}
