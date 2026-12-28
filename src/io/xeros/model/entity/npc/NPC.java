package io.xeros.model.entity.npc;

import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutProjectileDebug;

import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import io.xeros.Configuration;
import io.xeros.Server;

import io.xeros.content.bosses.Skotizo;
import io.xeros.content.bosses.doomofmokhaiotl.DoomofMokhaiotlNPC;
import io.xeros.content.bosses.vardorvis.Vardorvis;
import io.xeros.content.bosses.hydra.AlchemicalHydra;
import io.xeros.content.bosses.wildypursuit.FragmentOfSeren;
import io.xeros.content.combat.CombatHit;
import io.xeros.content.combat.Damage;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.common.CombatMethod;
import io.xeros.content.combat.common.CommonCombatMethod;
import io.xeros.content.skills.slayer.SlayerCombatMechanics;
import io.xeros.content.items.BarrowsEquipment;
import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.combat.npc.NPCCombatAttack;
import io.xeros.content.combat.npc.NPCCombatAttackHit;
import io.xeros.content.minigames.inferno.InfernoWaveData;
import io.xeros.content.minigames.pest_control.PestControl;
import io.xeros.content.minigames.arbograve.instance.ArbograveInstance;

import io.xeros.model.*;
import io.xeros.model.collisionmap.PathChecker;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.definitions.NpcDef;
import io.xeros.model.definitions.NpcStats;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.HealthStatus;
import io.xeros.model.entity.npc.actions.NPCHitPlayer;
import io.xeros.model.entity.npc.data.BlockAnimation;
import io.xeros.model.entity.npc.data.DeathAnimation;
import io.xeros.model.entity.npc.data.NpcCombatSounds;
import io.xeros.model.entity.npc.stats.NpcBonus;
import io.xeros.model.entity.npc.stats.NpcCombatDefinition;
import io.xeros.model.entity.npc.stats.NpcCombatSkill;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;
import io.xeros.model.entity.thrall.ThrallSystem;
import io.xeros.model.items.EquipmentSet;
import io.xeros.util.Location3D;
import io.xeros.util.Misc;
import io.xeros.util.Stream;
import lombok.Getter;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static io.xeros.model.entity.npc.NPCHandler.startAnimationHighPriority;

public class NPC extends Entity {

    public List<Player> localPlayers = new ArrayList<>();

    private static final Logger logger = LoggerFactory.getLogger(NPC.class);
    public int parentIndex;

    public NPCAction[] actions;
    @Getter
    @Setter
    private int npcId;

    public boolean isGodmode;

    public int summonedBy;
    public int absX, absY;
    public int heightLevel;
    @Setter
    @Getter
    private boolean unregister;

    public boolean isPet;
    public boolean isThrall;
//makeX, makeY is the target of home-walk!
    public int makeX;
    public int makeY;
    public int maxHit;
    @Setter
    public Direction walkDirection = Direction.NONE;
    @Setter
    @Getter
    public Direction runDirection = Direction.NONE;
    public int walkingType;

    public int lastX, lastY;
    public boolean summoner;
    public boolean ThrallSummoner;
    public boolean teleporting;
    public void clearTransformState() {
        this.transformId = -1;
        this.transformUpdateRequired = false;
    }
    public int parentNpc = -1;
    public List<Integer> children;

    public long lastRandomlySelectedPlayer = 0;

    public boolean transformUpdateRequired;
    public int transformId;
    public Location3D targetedLocation;
    private int npcHeadIcon = -2;
    private boolean npcHeadIconUpdateRequired;

    /**
     * attackType: 0 = melee, 1 = range, 2 = mage
     */
    public long lastSpecialAttack;

    public boolean spawnedMinions;

    @Setter
    @Getter
    private CombatType attackType;

    public int projectileId, projectileAngle, endGfx, spawnedBy, hitDelayTimer, hitDiff, actionTimer;
    public boolean applyDead;
    public boolean forceHitDelay;
    public boolean needRespawn;
    //walkingHome. if its = false (the flag that actually starts the home-walk)
    // The engine's NpcProcess only calls walkTowards(this, makeX, makeY) when walkingHome == true
    public boolean walkingHome;

    public boolean underAttack;
    @Getter
    private int playerAttackingIndex;
    @Getter
    private int npcAttackingIndex;
    public int killedBy;
    public int oldIndex;
    public int underAttackBy;
    public long lastDamageTaken;
    public boolean randomWalk;
    public boolean faceEntityUpdateRequired;
    public boolean hitUpdateRequired;
    public boolean forcedChatRequired;
    private boolean forceMovementUpdateRequired;
    private ForceMovement forceMovement;
    public String forcedText;
    public int FocusPointX = -1, FocusPointY = -1;
    public int face;
    public int totalAttacks;
    /**
     * -- SETTER --
     * Makes the npcs either able or unable to face other players
     *
     * @param facePlayer {@code true} if the npc can face players
     */
    @Setter
    private boolean facePlayer = true;
    @Setter
    @Getter
    private int projectileDelay;

    @Getter
    private NPCBehaviour behaviour = new NPCBehaviour();
    /**
     * -- GETTER --
     * An object containing specific information about the NPC such as the combat
     * level, default maximum health, the name, etcetera.
     *
     * @return the {@link NpcDef} object associated with this NPC
     */
    @Getter
    private final NpcDef definition;

    @Getter
    @Setter
    private long lastRandomWalk;
    private long lastRandomWalkHome;

    @Getter
    @Setter
    private long randomWalkDelay;
    @Getter
    @Setter
    private Position randomWalkDestination;
    private long randomStopDelay;

    @Getter
    private NpcStats defaultNpcStats;
    @Setter
    @Getter
    private NpcStats npcStats;
    private boolean Retaliate = true;

    @Setter
    private List<NPCAutoAttack> npcAutoAttacks = Lists.newArrayList();
    @Setter
    @Getter
    private NPCAutoAttack currentAttack;

    private NpcCombatDefinition npcCombatDefinition;


    public Boundary spawnBounds;

    public NPC(int npcId, Position position) {
        super();
        setNpcId(npcId);
        this.definition = NpcDef.forId(npcId);
        Preconditions.checkState(definition != null, "NPCDefinition cannot be null!");
        absX = makeX = position.getX();
        absY = makeY = position.getY();
        heightLevel = position.getHeight();
        setup();
        register();
        clearUpdateFlags();
        fetchDefaultNpcStats();
        setNpcCombatDefinition();
        updateCombatMethodFromNpcStats();
    }

    public NPC(int index, int npcId, NpcDef definition, NpcStats defaultNpcStats) {
        super(index);
        this.definition = definition;
        setNpcId(npcId);
        walkDirection = Direction.NONE;
        runDirection = Direction.NONE;
        setup();
        setDefaultNpcStats(defaultNpcStats);
        setNpcCombatDefinition();
        updateCombatMethodFromNpcStats();
    }

    public NPC(int index, int npcId, NpcDef definition) {
        super(index);
        this.definition = definition;
        setNpcId(npcId);
        walkDirection = Direction.NONE;
        runDirection = Direction.NONE;
        setup();
        fetchDefaultNpcStats();//
        setNpcCombatDefinition();
        updateCombatMethodFromNpcStats();
    }

    @Getter
    public CombatMethod combatMethod = null;

    public void setCombatMethod(CombatMethod combatMethod) {
        this.combatMethod = combatMethod;
        if (combatMethod instanceof CommonCombatMethod ccm) {
            ccm.set(this, null);
            ccm.init(this);
        }
    }

    private void updateCombatMethodFromNpcStats() {
        if (getNpcStats() != null && getNpcStats().scripts != null && getNpcStats().scripts.combat_ != null) {
            setCombatMethod(getNpcStats().scripts.newCombatInstance());
            return;
        }

        setCombatMethod(null);
    }

    private void setup() {
        setDead(false);
        applyDead = false;
        actionTimer = 0;
        randomWalk = true;
        if (definition.isRunnable()) {
            getBehaviour().setRunnable(true);
        }
    }

    public void setNpcCombatDefinition() {
        NpcCombatDefinition definition = NpcCombatDefinition.definitions.get(this.npcId);
        if (definition == null) {
            this.npcCombatDefinition = new NpcCombatDefinition(this);
        } else {
            this.npcCombatDefinition = new NpcCombatDefinition(definition);
        }
    }

    public NPC provideRespawnInstance() {
        return null;
    }

    private NpcStats resolveNpcStats() {
        NpcStats npcStats = NpcStats.forId(npcId);
        if (definition.getCombatLevel() > 0 || npcStats.getHitpoints() > 0) {
            return npcStats;
        }

        return NpcStats.builder().setAttackSpeed(4).createNpcStats();
    }

    private void fetchDefaultNpcStats() {
        setDefaultNpcStats(resolveNpcStats());
    }

    public void setDefaultNpcStats(NpcStats defaultNpcStats) {
        this.npcStats = defaultNpcStats;
        this.defaultNpcStats = defaultNpcStats;
        //this.defence = defaultNpcStats.getDefenceLevel();
        getHealth().setMaximumHealth(getNpcStats().getHitpoints());
        getHealth().reset();
    }

    public void reloadNpcData() {
        NpcStats reloadedNpcStats = resolveNpcStats();
        int currentHealth = getHealth().getCurrentHealth();
        int previousMaximumHealth = getHealth().getMaximumHealth();

        this.npcStats = reloadedNpcStats;
        this.defaultNpcStats = reloadedNpcStats;

        if (reloadedNpcStats.getHitpoints() > 0) {
            getHealth().setMaximumHealth(reloadedNpcStats.getHitpoints());

            if (previousMaximumHealth > 0) {
                int scaledCurrentHealth = (int) Math.ceil((double) currentHealth * reloadedNpcStats.getHitpoints() / previousMaximumHealth);
                getHealth().setCurrentHealth(Math.min(reloadedNpcStats.getHitpoints(), Math.max(0, scaledCurrentHealth)));
            } else {
                getHealth().setCurrentHealth(reloadedNpcStats.getHitpoints());
            }
        }

        setNpcCombatDefinition();
        updateCombatMethodFromNpcStats();
    }

    public boolean canBeAttacked(Entity entity) {
        return !PestControl.isShieldedPortal(this) && !PestControl.isProtectedNpc(this);
    }

    public boolean canBeDamaged(Entity entity) {
        if (entity instanceof NPC attacker && attacker.isThrall
                && SlayerCombatMechanics.isThrallImmune(this)) {
            return false;
        }
        return !PestControl.isShieldedPortal(this)
                && (!PestControl.isProtectedNpc(this) || entity == null || !entity.isPlayer());
    }

    /** Allows melee attacks when an NPC's terrain prevents ordinary path and line-of-sight checks. */
    public boolean canBeMeleedWithoutLineOfSight() {
        return false;
    }

    /** Allows player projectile attacks to ignore collision along the path to this NPC. */
    public boolean canIgnoreProjectileClipping() {
        return false;
    }

    public boolean shouldPathfindToTarget() {
        return true;
    }

    @Override
    public boolean isAutoRetaliate() {
        return Retaliate;
    }

    public void setAutoRetaliate(boolean bool) {
        Retaliate = bool;
    }

    public void onDeath() {
    }

    public void afterDeath() {
    }

    public int getDeathAnimation() {
        return DeathAnimation.handleEmote(getNpcId());
    }

    public int modifyDamage(Player player, int damage) {
        return player.getPerkSytem().applyNpcDamagePerks(this, damage);
    }

    public boolean forceAccuratePlayerAttack(Player attacker, CombatType combatType) {
        return false;
    }

    public int getAttackDistanceModifier(Player player, CombatType combatType) {
        if (combatType == CombatType.MELEE) {
            switch (getNpcId()) {
                case 9021:
                case 9022:
                case 9023:
                    // Hunllef's room clipping leaves standard 1-tile melee unreliable.
                    return 1;
            }
        }
        return 0;
    }

    @Override
    public boolean hasBlockAnimation() {
        return Arrays.stream(PestControl.PORTAL_DATA).noneMatch(data -> data[0] == getNpcId()) && getNpcId() != 2042 && getNpcId() != 2043 & getNpcId() != 2044
                && getNpcId() != 3127 && getNpcId() != 319 && getNpcId() != 8_359 && getNpcId() != Vardorvis.NPC_ID;
    }

    @Override
    public Animation getBlockAnimation() {
        return new Animation(BlockAnimation.getAnimation(getNpcId()));
    }

    @Override
    public void attackEntity(Entity entity) {
        if (entity.isPlayer()) {
            setPlayerAttackingIndex(entity.getIndex());
        }
    }

    @Override
    public boolean isNPC() {
        return true;
    }

    @Override
    public String toString() {
        return "NPC{" +
                "npcId=" + npcId +
                ", absX=" + absX +
                ", absY=" + absY +
                ", spawnX=" + makeX +
                ", spawnY=" + makeY +
                ", name='" + getName() + '\'' +
                ", index=" + getIndex() +
                ", instance=" + getInstance() +
                '}';
    }

    @Override
    public int getX() {
        return absX;
    }

    @Override
    public int getY() {
        return absY;
    }

    @Override
    public void setX(int x) {
        this.absX = x;
    }

    @Override
    public void setY(int y) {
        this.absY = y;
    }

    @Override
    public int getHeight() {
        return heightLevel;
    }

    @Override
    public void setHeight(int height) {
        this.heightLevel = height;
    }

    @Override
    public int getDefenceLevel() {
        return this.npcCombatDefinition.getLevel(NpcCombatSkill.DEFENCE);
    }

    //this is YOU hitting the NPC
    @Override
    public int getDefenceBonus(CombatType type, Entity attacker) {
        // Zulrah special handling
        if (type == CombatType.MAGE) {
            switch (getNpcId()) {
                case 2042: // Serpentine / green  zulrah
                    return 0;   // OSRS is -45, but your formula should not use negative here
                case 2043: // Magma / red
                    return 0;
                case 2044: // Tanzanite / blue
                    return 300;
            }
        }

        if (type == CombatType.RANGE) {
            switch (getNpcId()) {
                case 2042: // Serpentine / green
                    return 50;
                case 2043: // Magma / red
                    return 300;
                case 2044: // Tanzanite / blue
                    return 0;

            }
        }

        if (type == CombatType.MELEE) {
            switch (getNpcId()) {
                case 9021: // hunllef melee
                case 9022: // hunllef range
                case 9023: // hunllef mage
                    return 100;
            }
        }

        switch (type) {
            case MELEE:
                if (attacker.isPlayer()) {
                    switch (attacker.asPlayer().getCombatConfigs().getWeaponMode().getCombatStyle()) {
                        case STAB:
                            return getNpcStats().getStabDef();
                        case SLASH:
                            return getNpcStats().getSlashDef();
                        case CRUSH:
                            return getNpcStats().getCrushDef();
                    }
                }
                return getNpcStats().getSlashDef();

            case RANGE:
                return getNpcStats().getRangeDef();

            case MAGE:
                return getNpcStats().getMagicDef();
        }

        return 0;
    }

    @Override
    public void removeFromInstance() {
        if (getInstance() != null) {
            getInstance().remove(this);
        }
    }

    @Override
    public int getEntitySize() {
        return getSize();
    }

    public void register() {
        Preconditions.checkState(getIndex() == 0, "Already registered!");
        int index = Server.npcHandler.register(this);
        Preconditions.checkState(index != -1, "Cannot register npc!");
        setIndex(index);
        this.getRegionProvider().addNpcClipping(this);
    }

    /**
     * You should avoid using this unless you need instant deregistration.
     * If deregistration deffered to the next npc process with due, you should simply
     * call {@link NPC#unregister}. Calling this will cause issues, especially
     * if you're calling from inside the npc process, as that will still complete
     * after the npc has been unregistered.
     */
    public void unregisterInstant() {
        unregister();
        processDeregistration();
    }

    /**
     * Set the NPC to unregister on the next process.
     * If you need instant deregistration call this and {@link NPC#processDeregistration()}.
     */
    public void unregister() {
        setUnregister(true);
        this.getRegionProvider().removeNpcClipping(this);
    }

    /**
     * Called by the internal npc processing to finish deregistration of an NPC.
     * This is to prevent npcs from being unregistered while they are still processing.
     * You shouldn't call this method to remove an npc, use {@link NPC#unregister()}.
     */
    public boolean processDeregistration() {
        if (isUnregister() && getIndex() > 0) {
            CycleEventHandler.getSingleton().stopEvents(this);
            NPCHandler.clearNpcSlot(getIndex());
            setIndex(0);
            if (getInstance() != null) {
                getInstance().remove(this);//and this is what removes it from the instance :) all good
            }
            logger.debug("Unregistered {}", this);
            return true;
        }

        return false;
    }

    public void resetAttack() {
        setPlayerAttackingIndex(0);
        facePlayer(0);
        underAttack = false;
        randomWalk = true;
    }

    public void addChild(NPC npc) {
        Preconditions.checkState(npc.parentNpc == -1);
        npc.parentNpc = getIndex();
        if (children == null) {
            children = Lists.newArrayList(npc.getIndex());
        } else {
            children.add(npc.getIndex());
        }
    }

    public NPC getParent() {
        if (parentNpc != -1) {
            return NPCHandler.npcs[parentNpc];
        } else {
            return null;
        }
    }

    public List<NPC> getChildren() {
        if (children == null) {
            return Collections.emptyList();
        }
        return children.stream()
                .map(index -> NPCHandler.npcs[index])
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }
    public void process() {
        Server.npcHandler.getNpcProcess().process(getIndex());
    }


    public void selectAutoAttack(Entity entity) {
        Preconditions.checkState(!npcAutoAttacks.isEmpty(), "No auto attacks present!");
        List<NPCAutoAttack> viable = npcAutoAttacks.stream().filter(autoAttack -> autoAttack.getSelectAutoAttack() == null
                || autoAttack.getSelectAutoAttack().apply(new NPCCombatAttack(this, entity))).collect(Collectors.toList());
        Preconditions.checkState(!viable.isEmpty(), "No viable attacks can be found, npc: " + toString());
        currentAttack = viable.get(Misc.trueRand(viable.size()));
    }

    public boolean overlapsPlayerFootprint(Player player) {
        if (player == null || player.getHeight() != heightLevel) {
            return false;
        }
        int size = Math.max(1, getSize());
        int px = player.getX();
        int py = player.getY();
        return px >= absX && px < absX + size && py >= absY && py < absY + size;
    }

    public void attack(Player c, NPCAutoAttack npcAutoAttack) {
        if (lastX != getX() || lastY != getY()) {
            return;
        } else
            if (c.isInvisible() || isDead() || c.respawnTimer > 0) {
            return;
        } else if (c.getBankPin().requiresUnlock()) {
            c.getBankPin().open(2);
            return;
        } else if (!getPosition().inMulti() && underAttackBy > 0 && underAttackBy != c.getIndex()) {
            resetAttack();
            return;
        } else if (!getPosition().inMulti() && ((c.underAttackByPlayer > 0 && c.underAttackByNpc != getIndex())
                || (c.underAttackByNpc > 0 && c.underAttackByNpc != getIndex()))) {
            resetAttack();
            return;
        } else if (heightLevel != c.heightLevel) {
            resetAttack();
            return;
        }

        facePlayer(c.getIndex());

        if (overlapsPlayerFootprint(c)) {
            return;
        }

        if (getDistance(c.getX(), c.getY()) > ((double) npcAutoAttack.getDistanceRequiredForAttack()) + (getSize() > 1 ? 0.5 : 0.0)) {
            return;
        }

		/*if (getAttackType() == CombatType.MELEE) { // This fixes attacking throough walls
			if (!PathChecker.raycast(this, c, false)) {
				return;
			}
		}*/
        if (NPCHandler.projectileClipping && !npcAutoAttack.isIgnoreProjectileClipping()) {
            if (getAttackType() == null || getAttackType() == CombatType.MAGE || getAttackType() == CombatType.RANGE) {
                int x1 = absX;
                int y1 = absY;
                int z = heightLevel;
				/*if (!PathChecker.isProjectilePathClear(this, c, x1, y1, z, c.absX, c.absY)
						&& !PathChecker.isProjectilePathClear(this, c, c.absX, c.absY, z, x1, y1)) {
					return;
				}*/
                if (!PathChecker.raycast(this, c, true)
                        && !PathChecker.raycast(c, this, true))
                    return;
            }
        }

        attackTimer = npcAutoAttack.getAttackDelay();
        setAttackType(npcAutoAttack.getCombatType());
        oldIndex = c.getIndex();

        if (npcAutoAttack.getAnimation() != null)
            startAnimation(npcAutoAttack.getAnimation());
     //  startAnimationHighPriority(npcAutoAttack.getAnimation().getId(), this);
        if (npcAutoAttack.getStartGraphic() != null)
            startGraphic(npcAutoAttack.getStartGraphic());

        if (npcAutoAttack.isMultiAttack()) {
            Preconditions.checkState(npcAutoAttack.getSelectPlayersForMultiAttack() != null, "You must define a NPCAutoAttack#selectPlayersForMultiAttack");
            List<Player> targets = npcAutoAttack.getSelectPlayersForMultiAttack().apply(new NPCCombatAttack(this, c));
            NpcCombatSounds.attack(this, targets, npcAutoAttack.getAnimation() == null ? -1 : npcAutoAttack.getAnimation().getId());
            for (Player player : targets) {
                finishAutoAttack(player, npcAutoAttack);
            }
        } else {
            NpcCombatSounds.attack(this, c, npcAutoAttack.getAnimation() == null ? -1 : npcAutoAttack.getAnimation().getId());
            finishAutoAttack(c, npcAutoAttack);
            // in NPCAutoAttackHandler.attack(...)
//            if (getNpcId() == 12821) {
//                System.out.println("AUTO attack firing anim=" + npcAutoAttack.getAnimation().getId());
//            }
//            if (getNpcId() == 12821 /*sarachnis*/ && npcAutoAttack.getAnimation() != null) {
//                System.out.println("attack anim=" + npcAutoAttack.getAnimation().getId()
//                        + " randomWalk=" + randomWalk
//                        + " underAttack=" + underAttack
//                        + " atkIdx=" + npcAttackingIndex);
//            }
        }
    }

    public void attack(NPC c, NPCAutoAttack npcAutoAttack) {
        if (c.isGodmode) {
            System.out.println("Return attack godmode");
            return;
        } else if (!getPosition().inMulti() && !isThrall && underAttackBy > 0 && underAttackBy != c.getIndex()) {
            resetAttack();
            System.out.println("Return attack non multi #1");
            return;
        } else if (!getPosition().inMulti() && !isThrall) {
            resetAttack();
            System.out.println("Return attack non multi #2");
            return;
        } else if (heightLevel != c.heightLevel) {
            resetAttack();
            System.out.println("Return attack Height");
            return;
        }

        faceNPC(c.getIndex());

        if (getDistance(c.getX(), c.getY()) > ((double) npcAutoAttack.getDistanceRequiredForAttack()) + (getSize() > 1 ? 0.5 : 0.0)) {
            return;
        }

        if (NPCHandler.projectileClipping && !npcAutoAttack.isIgnoreProjectileClipping()) {
            if (getAttackType() == null || getAttackType() == CombatType.MAGE || getAttackType() == CombatType.RANGE) {
                if (!PathChecker.raycast(this, c, true)
                        && !PathChecker.raycast(c, this, true))
                    return;
            }
        }

        attackTimer = npcAutoAttack.getAttackDelay();
        setAttackType(npcAutoAttack.getCombatType());
//		oldIndex = c.getIndex();

        if (npcAutoAttack.getAnimation() != null)
            startAnimation(npcAutoAttack.getAnimation());
        if (npcAutoAttack.getStartGraphic() != null)
            startGraphic(npcAutoAttack.getStartGraphic());

        finishAutoAttack(c, npcAutoAttack);
    }
//finishAutoAttack is overloaded by parameter type:
//
//Method	Called when	Purpose
//finishAutoAttack(NPC c, NPCAutoAttack ...)	attack(NPC, NPCAutoAttack) → multi-attack path when the NPC is attacking another NPC	Used by Thralls, skeletons, any NPC-vs-NPC faking. It uses npcAutoAttack.getHitDelay() directly — it does NOT read the auto-calculate flag.
//finishAutoAttack(Player c, NPCAutoAttack ...)	attack(Player, NPCAutoAttack) → normal player-target path	Used by every boss attacking a player. This one reads isAutoCalculateHitDelay() and picks the delay accordingly.


    //attack(NPC, NPCAutoAttack) → multi-attack path when the NPC is attacking another NPC

//THIS: Used by Thralls, skeletons, any NPC-vs-NPC faking. It uses npcAutoAttack.getHitDelay() directly — it does NOT read the auto-calculate flag.


    private void finishAutoAttack(NPC c, NPCAutoAttack npcAutoAttack) {
        NPCCombatAttack npcCombatAttack = new NPCCombatAttack(this, c);

        if (npcAutoAttack.getOnAttack() != null)
            npcAutoAttack.getOnAttack().accept(npcCombatAttack);
        ProjectileBase attackProjectile = npcAutoAttack.getProjectile(npcCombatAttack);
        if (attackProjectile != null)
            attackProjectile.createTargetedProjectile(this, c).send(getInstance());

        Preconditions.checkState(npcAutoAttack.getHitDelay() > 0, "Hit delay is zero!");
        final NPC npc = this;
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                CombatHit hit = NPCHitPlayer.applyAutoAttackDamage(npc, c, npcAutoAttack);
                if (npcAutoAttack.getOnHit() != null)
                    npcAutoAttack.getOnHit().accept(NPCCombatAttackHit.of(npcCombatAttack, hit));
                container.stop();
            }
        }, npcAutoAttack.getHitDelay());
    }
//Used by every boss attacking a player. This one reads isAutoCalculateHitDelay() and picks the delay accordingly.


    private void finishAutoAttack(Player c, NPCAutoAttack npcAutoAttack) {
        c.underAttackByNpc = getIndex();
        c.singleCombatDelay2 = System.currentTimeMillis();
        BarrowsEquipment.registerCombatActivity(c);
        if (c.getOpenInterface() != 39960) {
            c.getPA().removeAllWindows();
        }

        NPCCombatAttack npcCombatAttack = new NPCCombatAttack(this, c);

        if (npcAutoAttack.getOnAttack() != null)
            npcAutoAttack.getOnAttack().accept(npcCombatAttack);
        ProjectileBase attackProjectile = npcAutoAttack.getProjectile(npcCombatAttack);
        if (attackProjectile != null)
            attackProjectile.createTargetedProjectile(this, c).send(getInstance());

        if (getAttackType() == CombatType.DRAGON_FIRE) {
            c.getCombatItems().absorbDragonfireDamageforDFS();
        }

        final NPC npc = this;

        // FIX: Only use auto-calculated delay if enabled, otherwise use manual hitDelay
        int effectiveHitDelay = npcAutoAttack.isAutoCalculateHitDelay()
                ? npcAutoAttack.calculateHitDelay(this, c)
                : npcAutoAttack.getHitDelay();

        if (effectiveHitDelay <= 0) effectiveHitDelay = 1;

        // Safety check
        if (effectiveHitDelay <= 0) {
            effectiveHitDelay = 1;
        }

        final long castTick = Server.getTickCount();
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (attackProjectile != null && TombsOfAmascutProjectileDebug.enabled(getInstance())) {
                    TombsOfAmascutProjectileDebug.resolved(getInstance(), "NPC " + getNpcId() + " auto-attack",
                            attackProjectile.getProjectileId(), castTick, c.getIndex());
                }
                CombatHit hit = NPCHitPlayer.applyAutoAttackDamage(npc, c, npcAutoAttack);
                if (npcAutoAttack.getOnHit() != null)
                    npcAutoAttack.getOnHit().accept(NPCCombatAttackHit.of(npcCombatAttack, hit));
                container.stop();
            }
        }, effectiveHitDelay);
    }

    public Position getFollowPosition() {
        switch (getNpcId()) {
            case Skotizo.AWAKENED_ALTAR_EAST:
                return new Position(1713, 9888);
            case Skotizo.AWAKENED_ALTAR_NORTH:
                return new Position(1694, 9903);
            case Skotizo.AWAKENED_ALTAR_SOUTH:
                return new Position(1696, 9872);
            case Skotizo.AWAKENED_ALTAR_WEST:
                return new Position(1679, 9888);
        }
        return null;
    }

    public Position getPosition() {
        return new Position(absX, absY, heightLevel);
    }

    public Position getCenterPosition() {
        Position position = getPosition();
        Position position2 = getPosition().translate(getSize() - 1, getSize() - 1);
        return new Position((position.getX() + position2.getX()) / 2, (position.getY() + position2.getY()) / 2, position.getHeight());
    }

    public void startAnimation(int animationId) {

        startAnimation(new Animation(animationId));
    }

    public void startAnimation(int animationId, AnimationPriority animationPriority) {
        startAnimation(new Animation(animationId, 0, animationPriority));
    }

    public void sendForceMovement(ForceMovement forceMovement) {
        this.forceMovement = forceMovement;
        forceMovementUpdateRequired = true;
        setUpdateRequired(true);
    }

    public void clearForceMovement() {
        this.forceMovement = null;
    }

    /**
     * Teleport
     *
     * @param x
     * @param y
     * @param z
     */
    public void teleport(int x, int y, int z) {
        teleport(new Position(x, y, z));
    }

    public void teleport(Position position) {
        randomWalkDestination = null;
        teleporting = true;
        setUpdateRequired(true);

        if (!this.isPet && !this.isThrall) {
            this.getRegionProvider().removeNpcClipping(this);
        }

        absX = position.getX();
        absY = position.getY();
        heightLevel = position.getHeight();

        if (!this.isPet && !this.isThrall) {
            this.getRegionProvider().addNpcClipping(this);
        }
    }

    /**
     * Sends the request to a client that the npc should be transformed into
     * another.
     */
    public void requestTransform(int id) {
        if (npcId != id) {
            transformId = id;
            setNpcId(id);
            transformUpdateRequired = true;
            setUpdateRequired(true);
            this.setNpcCombatDefinition();
        }
    }

    public void appendTransformUpdate(Stream str) {
        str.writeWordBigEndianA(transformId);
    }

    public void updateNPCMovement(Stream str) {
        if (runDirection.toInteger() == -1) {
            if (walkDirection.toInteger() == -1) {
                if (isUpdateRequired()) {
                    str.writeBits(1, 1);
                    str.writeBits(2, 0);
                } else {
                    str.writeBits(1, 0);
                }
            } else {
                str.writeBits(1, 1);
                str.writeBits(2, 1);
                str.writeBits(3, walkDirection.toInteger());
                str.writeBits(1, isUpdateRequired() ? 1 : 0);
            }
        } else {
            str.writeBits(1, 1);
            str.writeBits(2, 2);
            str.writeBits(3, walkDirection.toInteger());
            str.writeBits(3, runDirection.toInteger());
            str.writeBits(1, isUpdateRequired() ? 1 : 0);
        }
    }

    /**
     * Text update
     **/

    public void forceChat(String text) {
        forcedText = text;
        forcedChatRequired = true;
        setUpdateRequired(true);
    }

    public void appendMask80Update(Stream str) {
        str.writeUnsignedWord(graphics.size());
        Iterator<Graphic> iterator = graphics.iterator();
        while (iterator.hasNext()) {
            Graphic graphicObject = iterator.next();
            str.writeUnsignedWord(graphicObject.getId());
            str.writeDWord(graphicObject.getHeight() + (graphicObject.getDelay() & 0xFFFF));
            iterator.remove();
        }
        graphics.clear();
    }

    public void gfx100(int gfx) {
        startGraphic(new Graphic(gfx, 0, 100));
    }

    public void gfx100(int gfx, int height) {
        startGraphic(new Graphic(gfx, 0, height));
    }

    public void gfx0(int gfx) {
        startGraphic(new Graphic(gfx, 0, 0));
    }
//add npcs that ARE freezable or NOT here..well actually stuff like general graardor and his minions ARE freezable actually EVERY npc is freezable by default LOL except those return false
    @Override
    public boolean isFreezable() {
        return switch (getNpcId()) {
            case 2042, 2043, 2044, 5129, FragmentOfSeren.NPC_ID, 2205, 3129, 2215, 3162 -> false;
            default -> true;
        };
    }
    public boolean handleItemOnNpc(Player player, int itemId, int slot) {
        return false;
    }
    public void appendAnimUpdate(Stream str) {
        str.writeWordBigEndian(getAnimation().getId());
        str.writeByte(getAnimation().getDelay());
    }

    private void appendSetFocusDestination(Stream str) {
        str.writeWordBigEndian(FocusPointX);
        str.writeWordBigEndian(FocusPointY);
    }

    public void facePosition(Position position) {
        facePosition(position.getX(), position.getY());
    }

    public void facePosition(int x, int y) {
        FocusPointX = 2 * x + 1;
        FocusPointY = 2 * y + 1;
        setUpdateRequired(true);
    }

    public void appendFaceEntity(Stream str) {
        str.writeUnsignedWord(face);
    }

    public void facePlayer(int player) {
        if (getNpcId() == Npcs.MAX_DUMMY) {
            return;
        }

        if (!facePlayer) {
            if (face == -1) {
                return;
            }
            face = -1;
        } else {
            face = player + 32768;
        }
        faceEntityUpdateRequired = true;
        setUpdateRequired(true);
    }

    public void faceNPC(int index) {
        face = index;
        faceEntityUpdateRequired = true;
        setUpdateRequired(true);
    }

    public void appendForcedMovementUpdate(Player player, Stream str) {
        str.writeByte(forceMovement.getStart(player).getX());
        str.writeByte(forceMovement.getStart(player).getY());
        str.writeByte(forceMovement.getEnd(player).getX());
        str.writeByte(forceMovement.getEnd(player).getY());
        str.writeUnsignedWord(forceMovement.getMoveCycleStart());
        str.writeUnsignedWord(forceMovement.getMoveCycleEnd());
        str.writeByte(forceMovement.getMoveDirection());
    }

    public void appendNPCUpdateBlock(Player player, Stream str) {
        if (!isUpdateRequired())
            return;
        int updateMask = 0;
        if (forceMovementUpdateRequired)
            updateMask |= 0x100;
        if (isAnimationUpdateRequired())
            updateMask |= 0x10;
        if (hitUpdateRequired2)
            updateMask |= 8;
        if (isGfxUpdateRequired())
            updateMask |= 0x80;
        if (faceEntityUpdateRequired)
            updateMask |= 0x20;
        if (forcedChatRequired)
            updateMask |= 1;
        if (hitUpdateRequired)
            updateMask |= 0x40;
        if (transformUpdateRequired)
            updateMask |= 2;
        if (FocusPointX != -1)
            updateMask |= 4;
        if (isTintingUpdateRequired())
            updateMask |= 0x200;
        if (npcHeadIconUpdateRequired)
            updateMask |= 0x400;

        str.writeUnsignedWord(updateMask);

        if (forceMovementUpdateRequired)
            appendForcedMovementUpdate(player, str);
        if (isAnimationUpdateRequired())
            appendAnimUpdate(str);
        if (hitUpdateRequired2)
            appendHitUpdate2(str);
        if (isGfxUpdateRequired())
            appendMask80Update(str);
        if (faceEntityUpdateRequired)
            appendFaceEntity(str);
        if (forcedChatRequired) {
            str.writeString(forcedText);
        }
        if (hitUpdateRequired)
            appendHitUpdate(str);
        if (transformUpdateRequired)
            appendTransformUpdate(str);
        if (FocusPointX != -1)
            appendSetFocusDestination(str);
        if (isTintingUpdateRequired())
            appendTintingUpdate(str);
        if (npcHeadIconUpdateRequired)
            str.writeByte(npcHeadIcon < 0 ? 255 : npcHeadIcon);
    }

    public void setNpcHeadIcon(int icon) {
        if (icon < -1 || icon >= 18) {
            throw new IllegalArgumentException("NPC head icon must be -1 or between 0 and 17: " + icon);
        }
        if (npcHeadIcon != icon) {
            npcHeadIcon = icon;
            npcHeadIconUpdateRequired = true;
            setUpdateRequired(true);
        }
    }

    private void appendTintingUpdate(Stream str) {
        str.writeUnsignedWord(tinting().delay());
        str.writeUnsignedWord(tinting().duration() + tinting().delay());
        str.writeByte(tinting().hue());
        str.writeByte(tinting().saturation());
        str.writeByte(tinting().luminance());
        str.writeByte(tinting().opacity());
    }

    public void clearUpdateFlags() {
        setUpdateRequired(false);
        forcedChatRequired = false;
        hitUpdateRequired = false;
        hitUpdateRequired2 = false;
        faceEntityUpdateRequired = false;
        transformUpdateRequired = false;
        npcHeadIconUpdateRequired = false;
        forcedText = null;
        walkDirection = Direction.NONE;
        runDirection = Direction.NONE;
        FocusPointX = -1;
        FocusPointY = -1;
        teleporting = false;
        forceMovementUpdateRequired = false;
        resetAfterUpdate();
    }

    @Override
    public void resetWalkingQueue() {
        setMovement(Direction.NONE);
    }

    public void setMovement(Direction walkDirection) {
        setMovement(walkDirection, Direction.NONE);
    }

    public void setMovement(Direction walkDirection, Direction runDirection) {
        setWalkDirection(walkDirection);
        setRunDirection(runDirection);
    }

    public void moveTowards(int x, int y) {
        moveTowards(x, y, false, false);
    }

    public void moveTowards(int x, int y, boolean checkClipping) {
        moveTowards(x, y, false, checkClipping);
    }

    public void moveTowards(int x, int y, boolean run, boolean checkClipping) {
        resetWalkingQueue();
        Position moveTowards = new Position(x, y, heightLevel);
        Direction dir1 = Direction.fromDeltas(getPosition(), moveTowards);
        if (!checkClipping || NPCDumbPathFinder.canMoveTo(this, getPosition(), dir1)) {
            setWalkDirection(dir1);
        } else {
            resetWalkingQueue();
            return;
        }

        Position walked = new Position(absX + walkDirection.x(), absY + walkDirection.y());

        if (walked.equals(moveTowards)) {
            return;
        }

        if ((behaviour.isRunnable() || run) && (!checkClipping || NPCDumbPathFinder.canMoveTo(this, walked, runDirection))) {
            setRunDirection(Direction.fromDeltas(walked, moveTowards));
        }
    }

    public boolean revokeWalkingPrivilege;

    public void processMovement() {
        if (revokeWalkingPrivilege)
            return;
        if (walkDirection != Direction.NONE) {
            if (freezeTimer != 0 || (forceMovement != null && !forceMovement.isActive()) || teleporting) {
                resetWalkingQueue();
            } else {
                if (!this.isPet && !this.isThrall)
                    this.getRegionProvider().removeNpcClipping(this);

                absX += walkDirection.x() + runDirection.x();
                absY += walkDirection.y() + runDirection.y();

                if (!this.isPet && !this.isThrall)
                    this.getRegionProvider().addNpcClipping(this);

                setUpdateRequired(true);
            }
        } else {
            Preconditions.checkState(runDirection == Direction.NONE, "How can you walk before you run?");
        }
        //dir >>= 1; // TODO is this needed, commented out when adding npc running?
    }

    @Override
    public void appendHitUpdate(Stream str) {
        if (getHealth().getCurrentHealth() <= 0) {
            setDead(true);
        }
        if (hitmark1 != null && !hitmark1.isMiss() && hitDiff == 0) {
            hitmark1 = Hitmark.MISS;
        }
        // temp
        str.writeDWord(hitDiff);
        if (hitmark1 != null) {
            str.writeByte(hitmark1.getId());
        } else {
            str.writeByte(0);
        }
        str.writeDWord(playerHitIndex + 32_768);
        str.writeDWord(health.getCurrentHealth());
        str.writeDWord(health.getMaximumHealth());
    }

    public int hitDiff2;
    public boolean hitUpdateRequired2;


    @Override
    public void appendHitUpdate2(Stream str) {
        if (getHealth().getCurrentHealth() <= 0) {
            setDead(true);
        }
        if (hitmark2 != null && !hitmark2.isMiss() && hitDiff2 == 0) {
            hitDiff2 = 0;
            hitmark2 = Hitmark.MISS;
        }
        str.writeDWord(hitDiff2);
        if (hitmark2 != null) {
            str.writeByte(hitmark2.getId());
        } else {
            str.writeByte(0);
        }
        str.writeDWord(playerHitIndex2 + 32768);//ah ok u do have 2 just checking
        str.writeDWord(getHealth().getCurrentHealth());
        str.writeDWord(getHealth().getMaximumHealth());
    }
//

    public void lowerDefence(double percent) {
        Preconditions.checkArgument(percent > 0 && percent <= 1, "Percent out of bounds.");
        int defence = getDefence();
        int loweredDefence = (int) (defence * (1.0 - percent));
        if (loweredDefence < 0) {
            loweredDefence = 0;
        }
        this.npcCombatDefinition.setLevel(NpcCombatSkill.DEFENCE, loweredDefence);
    }

    public void drainDefence(int amount) {
        if (amount <= 0) {
            return;
        }

        this.npcCombatDefinition.setLevel(NpcCombatSkill.DEFENCE, Math.max(0, getDefence() - amount));
    }

    public void increaseDefence(int newDefence) {
        this.npcCombatDefinition.setLevel(NpcCombatSkill.DEFENCE, newDefence);
    }

    public int getDefence() {
        return this.npcCombatDefinition.getLevel(NpcCombatSkill.DEFENCE);
    }

    public boolean inRaids() {
        return (getX() > 3210 && getX() < 3368 && getY() > 5137 && getY() < 5759);
    }

    public boolean inXeric() {
        return (getX() > 3217 && getX() < 3247 && getY() > 4817 && getY() < 4851);
    }

    public int getSize() {
        if (definition == null)
            return 1;
        return definition.getSize();
    }

    public String getName() {
        return getDefinition().getName();
    }

    @Override
    public void appendHeal(int amount, Hitmark hitmark) {
        getHealth().increase(amount);
        if (!hitUpdateRequired) {
            hitUpdateRequired = true;
            hitDiff = amount;
            hitmark1 = hitmark;
        } else if (!hitUpdateRequired2) {
            hitUpdateRequired2 = true;
            hitDiff2 = amount;
            hitmark2 = hitmark;
        }
        setUpdateRequired(true);
    }

    public void appendCombatDamage(Player attacker, Damage damage) {
        appendDamage(attacker, damage.getAmount(), damage.getHitmark());
    }

    @Override
    public void appendDamage(Entity entity, int damage, Hitmark hitmark) {
        int healthBeforeDamage = getHealth().getCurrentHealth();
        if (entity != null && entity.isPlayer()) {
            Player player = (Player) entity;
            damage = modifyDamage(player, damage);
            if (!canBeDamaged(player)) {
                damage = 0;
            }

            if (damage > 0 && hitmark == Hitmark.MISS) {
                hitmark = Hitmark.HIT;
            }

            NpcCombatSounds.hit(this, player);
            addDamageTaken(player, damage);


            playerHitIndex = player.getIndex();
        }

        if (damage <= 0) {
            damage = 0;
            hitmark = Hitmark.MISS;
        }
        if (getHealth().getCurrentHealth() - damage < 0) {
            damage = getHealth().getCurrentHealth();
        }
        if (getNpcId() != Npcs.MAX_DUMMY) {
            getHealth().reduce(damage);
            if (getHealth().getCurrentHealth() <= 0) {
                setDead(true);//whats sets the npc to dead = true;
            }
        }
        if (entity instanceof Player && getInstance() instanceof ArbograveInstance) {
            int actualDamage = healthBeforeDamage - getHealth().getCurrentHealth();
            if (actualDamage > 0) {
                ((ArbograveInstance) getInstance()).addCombatPoints((Player) entity, actualDamage);
            }
        }
        if (!hitUpdateRequired) {
            if (entity != null && entity.isPlayer()) {
                playerHitIndex = entity.asPlayer().getIndex();
            }
            hitUpdateRequired = true;
            hitDiff = damage;
            hitmark1 = hitmark;
        } else if (!hitUpdateRequired2) {
            if (entity != null && entity.isPlayer()) {
                playerHitIndex2 = entity.asPlayer().getIndex();
            }
            hitUpdateRequired2 = true;
            hitDiff2 = damage;
            hitmark2 = hitmark;
        }
        super.lastDamageTaken = damage;
        setUpdateRequired(true);
    }

    public List<Player> getCombatSoundListeners() {
        long cutoff = System.currentTimeMillis() - TimeUnit.MINUTES.toMillis(5);
        List<Player> listeners = new ArrayList<>();
        for (Map.Entry<Entity, List<Damage>> entry : damageTaken.entrySet()) {
            if (!(entry.getKey() instanceof Player)) {
                continue;
            }
            Player player = (Player) entry.getKey();
            if (player.isDisconnected() || listeners.contains(player)) {
                continue;
            }
            boolean fought = entry.getValue().stream()
                    .filter(Objects::nonNull)
                    .anyMatch(damage -> damage.getAmount() > 0 && damage.getTimestamp() >= cutoff);
            if (fought) {
                listeners.add(player);
            }
        }
        return listeners;
    }

    @Override
    public boolean susceptibleTo(HealthStatus status) {
        switch (getNpcId()) {
            case 2042:
            case 2043:
            case 2044:
            case 6720:
            case 7413:

            case 5129:
            case FragmentOfSeren.NPC_ID:
            case 7604:
            case 7605:
            case 7606:
                return false;
        }

        if (status == HealthStatus.POISON) {
            return !defaultNpcStats.isPoisonImmune();
        } else if (status == HealthStatus.VENOM) {
            return !defaultNpcStats.isVenomImmune();
        }

        return true;
    }

    public List<NPCAutoAttack> getNpcAutoAttacks() {
        return Collections.unmodifiableList(npcAutoAttacks);
    }

    public boolean isDeadOrDying() {
        return isDead() || needRespawn || getHealth().getCurrentHealth() == 0;
    }

    public boolean isDead() {
        return isDead;
    }

    public void setDead(boolean dead) {
        isDead = dead;
    }



    public void setPlayerAttackingIndex(int playerAttackingIndex) {
        if (this.playerAttackingIndex != playerAttackingIndex) {
            this.playerAttackingIndex = playerAttackingIndex;
        }
    }

    public void setNpcAttackingIndex(int npcAttackingIndex) {
        if (this.npcAttackingIndex != npcAttackingIndex) {
            this.npcAttackingIndex = npcAttackingIndex;
        }
    }


    public NpcCombatDefinition getCombatDefinition() {
        return this.npcCombatDefinition;
    }

    /**
     * True if this NPC is treated as a demon for demonbane weapons (Arclight, Burning claws, etc).
     * Prefers {@code "demon": true} from {@code npc_stats.json}; falls back to {@link Configuration#DEMON_IDS}.
     */
    public boolean isDemon() {
        NpcStats stats = getNpcStats();
        if (stats != null && stats.isDemon()) {
            return true;
        }
        return Misc.linearSearch(Configuration.DEMON_IDS, this.npcId) != -1;
    }

    public boolean isUndead() {
        return Misc.linearSearch(Configuration.UNDEAD_NPCS, this.npcId) != -1;
    }

    public boolean isDragon() {
        return Misc.linearSearch(Configuration.DRAG_IDS, this.npcId) != -1;
    }

    public boolean isLeafy() {
        return Misc.linearSearch(Configuration.LEAF_IDS, this.npcId) != -1;
    }
//this is what ACTUALLY gets the npc bonus
    @Override
    public int getBonus(Bonus bonus) {
        NpcCombatDefinition definition = this.getCombatDefinition();
        if (definition == null) {
            return 0;
        }

        return switch (bonus) {
            case ATTACK_STAB, ATTACK_SLASH, ATTACK_CRUSH -> definition.getAttackBonus(NpcBonus.ATTACK_BONUS);
            case ATTACK_MAGIC -> definition.getAttackBonus(NpcBonus.MAGIC_BONUS);
            case ATTACK_RANGED -> definition.getAttackBonus(NpcBonus.RANGE_BONUS);
            case DEFENCE_STAB -> definition.getDefenceBonus(NpcBonus.STAB_BONUS);
            case DEFENCE_SLASH -> definition.getDefenceBonus(NpcBonus.SLASH_BONUS);
            case DEFENCE_CRUSH -> definition.getDefenceBonus(NpcBonus.CRUSH_BONUS);
            case DEFENCE_MAGIC -> definition.getDefenceBonus(NpcBonus.MAGIC_BONUS);
            case DEFENCE_RANGED -> definition.getDefenceBonus(NpcBonus.RANGE_BONUS);
            case MAGIC_DMG -> definition.getAttackBonus(NpcBonus.MAGIC_STRENGTH_BONUS);
            default -> 0;
        };

    }

}
