package com.hidecombatxp;

import com.google.inject.Provides;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import static net.runelite.api.ScriptID.XPDROPS_SETDROPSIZE;
import net.runelite.api.Skill;
import net.runelite.api.events.BeforeRender;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.ScriptPreFired;
import net.runelite.api.events.StatChanged;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.SpriteID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;

@Slf4j
@PluginDescriptor(
	name = "Hide Combat XP Progress Bars",
	description = "Hides the top XP bar/counter for Attack, Strength, Defence, Ranged, Magic and Hitpoints. Combat XP drops can also be hidden. Prayer and non-combat skills are untouched.",
	tags = {"xp", "drop", "xpdrop", "experience", "hide", "combat", "prayer", "bar", "progress"}
)
public class HideCombatXpPlugin extends Plugin
{
	/**
	 * The six combat skills this plugin can hide. Prayer is deliberately NOT included.
	 */
	private static final Set<Skill> COMBAT_SKILLS = Collections.unmodifiableSet(EnumSet.of(
		Skill.ATTACK,
		Skill.STRENGTH,
		Skill.DEFENCE,
		Skill.RANGED,
		Skill.MAGIC,
		Skill.HITPOINTS
	));

	private static final Map<Integer, Skill> SKILL_BY_SPRITE = new HashMap<>();

	static
	{
		SKILL_BY_SPRITE.put(SpriteID.Staticons.ATTACK, Skill.ATTACK);
		SKILL_BY_SPRITE.put(SpriteID.Staticons.STRENGTH, Skill.STRENGTH);
		SKILL_BY_SPRITE.put(SpriteID.Staticons.DEFENCE, Skill.DEFENCE);
		SKILL_BY_SPRITE.put(SpriteID.Staticons.RANGED, Skill.RANGED);
		SKILL_BY_SPRITE.put(SpriteID.Staticons.PRAYER, Skill.PRAYER);
		SKILL_BY_SPRITE.put(SpriteID.Staticons.MAGIC, Skill.MAGIC);
		SKILL_BY_SPRITE.put(SpriteID.Staticons.HITPOINTS, Skill.HITPOINTS);
		SKILL_BY_SPRITE.put(SpriteID.Staticons.AGILITY, Skill.AGILITY);
		SKILL_BY_SPRITE.put(SpriteID.Staticons.HERBLORE, Skill.HERBLORE);
		SKILL_BY_SPRITE.put(SpriteID.Staticons.THIEVING, Skill.THIEVING);
		SKILL_BY_SPRITE.put(SpriteID.Staticons.CRAFTING, Skill.CRAFTING);
		SKILL_BY_SPRITE.put(SpriteID.Staticons.FLETCHING, Skill.FLETCHING);
		SKILL_BY_SPRITE.put(SpriteID.Staticons.MINING, Skill.MINING);
		SKILL_BY_SPRITE.put(SpriteID.Staticons.SMITHING, Skill.SMITHING);
		SKILL_BY_SPRITE.put(SpriteID.Staticons.FISHING, Skill.FISHING);
		SKILL_BY_SPRITE.put(SpriteID.Staticons.COOKING, Skill.COOKING);
		SKILL_BY_SPRITE.put(SpriteID.Staticons.FIREMAKING, Skill.FIREMAKING);
		SKILL_BY_SPRITE.put(SpriteID.Staticons.WOODCUTTING, Skill.WOODCUTTING);
		SKILL_BY_SPRITE.put(SpriteID.Staticons2.RUNECRAFT, Skill.RUNECRAFT);
		SKILL_BY_SPRITE.put(SpriteID.Staticons2.SLAYER, Skill.SLAYER);
		SKILL_BY_SPRITE.put(SpriteID.Staticons2.FARMING, Skill.FARMING);
		SKILL_BY_SPRITE.put(SpriteID.Staticons2.HUNTER, Skill.HUNTER);
		SKILL_BY_SPRITE.put(SpriteID.Staticons2.CONSTRUCTION, Skill.CONSTRUCTION);
		SKILL_BY_SPRITE.put(SpriteID.Staticons2.SAILING, Skill.SAILING);
	}

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private HideCombatXpConfig config;

	private final Set<Integer> hiddenDrops = new HashSet<>();
	private final Map<Skill, Integer> previousXp = new EnumMap<>(Skill.class);
	private Skill lastXpSkill;
	private boolean trackerHiddenByUs;

	@Provides
	HideCombatXpConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(HideCombatXpConfig.class);
	}

	@Override
	protected void startUp()
	{
		hiddenDrops.clear();
		previousXp.clear();
		lastXpSkill = null;
		trackerHiddenByUs = false;
		log.debug("Hide Combat XP Progress Bars started");
	}

	@Override
	protected void shutDown()
	{
		clientThread.invoke(() ->
		{
			for (int widgetId : hiddenDrops)
			{
				final Widget drop = client.getWidget(widgetId);
				if (drop != null)
				{
					drop.setHidden(false);
				}
			}
			hiddenDrops.clear();

			if (trackerHiddenByUs)
			{
				setTrackerHidden(false);
				trackerHiddenByUs = false;
			}
		});
		previousXp.clear();
		lastXpSkill = null;
		log.debug("Hide Combat XP Progress Bars stopped");
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() == GameState.LOGIN_SCREEN || event.getGameState() == GameState.HOPPING)
		{
			previousXp.clear();
			lastXpSkill = null;
		}
	}

	@Subscribe
	public void onStatChanged(StatChanged statChanged)
	{
		final Skill skill = statChanged.getSkill();
		final int xp = statChanged.getXp();
		final Integer prev = previousXp.put(skill, xp);
		if (prev != null && xp > prev)
		{
			lastXpSkill = skill;
		}
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (!HideCombatXpConfig.GROUP.equals(event.getGroup()))
		{
			return;
		}

		clientThread.invoke(() ->
		{
			if (!config.hideXpDrops())
			{
				for (int widgetId : hiddenDrops)
				{
					final Widget drop = client.getWidget(widgetId);
					if (drop != null)
					{
						drop.setHidden(false);
					}
				}
				hiddenDrops.clear();
			}

			if (!config.hideXpTracker() && trackerHiddenByUs)
			{
				setTrackerHidden(false);
				trackerHiddenByUs = false;
			}
		});
	}

	@Subscribe(priority = 1)
	public void onScriptPreFired(ScriptPreFired scriptPreFired)
	{
		if (scriptPreFired.getScriptId() != XPDROPS_SETDROPSIZE)
		{
			return;
		}

		final int intStackSize = client.getIntStackSize();
		if (intStackSize < 4)
		{
			return;
		}

		final int widgetId = client.getIntStack()[intStackSize - 4];
		final Widget xpDrop = client.getWidget(widgetId);
		if (xpDrop == null)
		{
			return;
		}

		if (config.hideXpDrops() && shouldHideDrop(xpDrop))
		{
			xpDrop.setHidden(true);
			hiddenDrops.add(widgetId);
		}
		else if (hiddenDrops.remove(widgetId))
		{
			xpDrop.setHidden(false);
		}
	}

	private boolean shouldHideDrop(Widget xpDrop)
	{
		final Widget[] children = xpDrop.getChildren();
		if (children == null || children.length < 2)
		{
			return false;
		}

		final Set<Skill> hiddenSkills = getHiddenSkills();
		boolean sawSkillIcon = false;

		for (int i = 1; i < children.length; i++)
		{
			final Widget child = children[i];
			if (child == null)
			{
				continue;
			}

			final Skill skill = SKILL_BY_SPRITE.get(child.getSpriteId());
			if (skill == null)
			{
				return false;
			}

			sawSkillIcon = true;
			if (!hiddenSkills.contains(skill))
			{
				return false;
			}
		}

		return sawSkillIcon;
	}

	@Subscribe
	public void onBeforeRender(BeforeRender beforeRender)
	{
		if (!config.hideXpTracker())
		{
			return;
		}

		final Skill skill = getTrackerSkill();
		final boolean shouldHide = skill != null && getHiddenSkills().contains(skill);

		if (shouldHide)
		{
			setTrackerHidden(true);
			trackerHiddenByUs = true;
		}
		else if (trackerHiddenByUs)
		{
			setTrackerHidden(false);
			trackerHiddenByUs = false;
		}
	}

	/**
	 * Determines which skill the in-game top XP bar/counter is currently showing.
	 * Uses COUNTER_ICON when visible; falls back to the last skill that gained XP
	 * if the player has Counter set to Off and only the Progress Bar visible.
	 */
	private Skill getTrackerSkill()
	{
		final Widget icon = client.getWidget(InterfaceID.XpDrops.COUNTER_ICON);
		if (icon != null && !icon.isSelfHidden() && icon.getSpriteId() > 0)
		{
			// If showing a recognized skill icon, return it; if showing Total XP icon, return null.
			return SKILL_BY_SPRITE.get(icon.getSpriteId());
		}
		return lastXpSkill;
	}

	private void setTrackerHidden(boolean hidden)
	{
		final Widget counter = client.getWidget(InterfaceID.XpDrops.COUNTER_CONTAINER);
		if (counter != null)
		{
			counter.setHidden(hidden);
		}
		final Widget progress = client.getWidget(InterfaceID.XpDrops.PROGRESS_CONTAINER);
		if (progress != null)
		{
			progress.setHidden(hidden);
		}
	}

	private Set<Skill> getHiddenSkills()
	{
		final Set<Skill> skills = EnumSet.noneOf(Skill.class);
		if (config.hideAttack())
		{
			skills.add(Skill.ATTACK);
		}
		if (config.hideStrength())
		{
			skills.add(Skill.STRENGTH);
		}
		if (config.hideDefence())
		{
			skills.add(Skill.DEFENCE);
		}
		if (config.hideRanged())
		{
			skills.add(Skill.RANGED);
		}
		if (config.hideMagic())
		{
			skills.add(Skill.MAGIC);
		}
		if (config.hideHitpoints())
		{
			skills.add(Skill.HITPOINTS);
		}
		skills.retainAll(COMBAT_SKILLS);
		return skills;
	}
}
