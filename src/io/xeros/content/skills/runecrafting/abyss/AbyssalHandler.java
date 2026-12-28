package io.xeros.content.skills.runecrafting.abyss;


import io.xeros.content.skills.Skill;
import io.xeros.content.skills.mining.Pickaxe;
import io.xeros.content.skills.woodcutting.Hatchet;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.player.Player;
import io.xeros.util.Misc;

import static io.xeros.model.Items.TINDERBOX;

public class AbyssalHandler {
//guide: THIS is the CORRECT way to do handling of objects from another class!
    public static boolean handleAbyssalTeleport(Player player, int objectId) {
        switch (objectId) {
            case 26208:
                CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
                    @Override
                    public void execute(CycleEventContainer container) {
                        player.startAnimation(844);


                            player.getPlayerAssistant().movePlayer(3038, 4846, 0);


                        container.stop();
                    }

                    @Override
                    public void onStopped() {
                    }
                }, 5);
                return true;

            case 26250:
            case 26192:
                CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
                    @Override
                    public void execute(CycleEventContainer container) {
                        player.startAnimation(844);
                        boolean didwepass = false;

                        if (Misc.random(100) < (player.playerLevel[Player.playerAgility] + 1)) {
                            didwepass = true;
                        }

                        if (didwepass) {
                            if (objectId == 26250) {
                                player.getPlayerAssistant().movePlayer(3049, 4841, 0);
                            } else {
                                player.getPlayerAssistant().movePlayer(3028, 4840, 0);
                            }
                            player.getPA().addSkillXPMultiplied(25, Player.playerAgility, true);
                        } else {
                            player.sendMessage("You fail to pass the obstacle.");
                        }

                        container.stop();
                    }

                    @Override
                    public void onStopped() {
                    }
                }, 5);
                return true;

            case 26251:
            case 26191:
                CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
                    @Override
                    public void execute(CycleEventContainer container) {
                        player.startAnimation(881);
                        boolean didwepass = false;

                        if (Misc.random(100) < (player.playerLevel[Player.playerThieving] + 1)) {
                            didwepass = true;
                        }

                        if (didwepass) {
                            if (objectId == 26251) {
                                player.getPlayerAssistant().movePlayer(3051, 4839, 0);
                            } else {
                                player.getPlayerAssistant().movePlayer(3028, 4840, 0);
                            }
                            player.getPA().addSkillXPMultiplied(25, Player.playerThieving, true);
                        } else {
                            player.sendMessage("You fail to pass the obstacle.");
                        }

                        container.stop();
                    }

                    @Override
                    public void onStopped() {
                    }
                }, 5);
                return true;
            case 34748:// air altar portal
                if (player.objectX == 2841 && player.objectY == 4828) {
                    player.getPlayerAssistant().startTeleport(2983, 3293, 0, "modern",false);
                }
                return true;

            case 34749:// mind altar portal
                if (player.objectX == 2793 && player.objectY == 4827) {
                    player.getPlayerAssistant().startTeleport(2980, 3514, 0, "modern",false);
                }
                return true;

            case 34750:// water altar portal
                if (player.objectX == 2727 && player.objectY == 4832) {
                    player.getPlayerAssistant().startTeleport(3184, 3162, 0, "modern",false);
                }
                return true;

            case 34751:// earth rune portal
                if (player.objectX == 2655 && player.objectY == 4829) {
                    player.getPlayerAssistant().startTeleport(3308, 3476, 0, "modern",false);
                }
                return true;

            case 34752:// fire rune portal
                if (player.objectX == 2574 && player.objectY == 4850) {
                    player.getPlayerAssistant().startTeleport(3311, 3256, 0, "modern",false);
                }
                return true;

            case 34753:// body altar portal
                if (player.objectX == 2523 && player.objectY == 4825) {
                    player.getPlayerAssistant().startTeleport(3051, 3444, 0, "modern",false);
                }
                return true;

            case 34754:// cosmic altar portal
                if (player.objectX == 2163 && player.objectY == 4833 || player.objectX == 2142 && player.objectY == 4854 || player.objectX == 2121 && player.objectY == 4833 || player.objectX == 2412 && player.objectY == 4812) {
                    player.getPlayerAssistant().startTeleport(2410, 4379, 0, "modern",false);
                }
                return true;

            case 34755:// law altar portal
                if (player.objectX == 2464 && player.objectY == 4817) {
                    player.getPlayerAssistant().startTeleport(2857, 3379, 0, "modern",false);
                }
                return true;

            case 34756:// nature portal altar
                if (player.objectX == 2400 && player.objectY == 4834) {
                    player.getPlayerAssistant().startTeleport(2866, 3022, 0, "modern",false);
                }
                return true;

            case 34757:
                if (player.objectX == 3233 && player.objectY == 9312) {// desert
                    // treasure
                    // portal
                    player.getPlayerAssistant().startTeleport(3233, 2887, 0, "modern",false);
                } else if (player.objectX == 2282 && player.objectY == 4837) {// chaos
                    // altar
                    // portal
                    player.getPlayerAssistant().startTeleport(3062, 3593, 0, "modern",false);
                }
                return true;

            case 34758:// death altar portal
                if (player.objectX == 2208 && player.objectY == 4829) {
                    player.getPlayerAssistant().startTeleport(1863, 4639, 0,
                            "modern",false);
                }
                return true;
            case 34759:// wrath altar portal

                player.getPlayerAssistant().startTeleport(2013, 3650, 0,
                        "modern",false);

                return true;
            case 43478:// blood altar portal

                player.getPlayerAssistant().startTeleport(2013, 3650, 0,
                        "modern",false);

                return true;
            case 26252:
            case 26190:
                if (!player.getItems().playerHasItem(TINDERBOX)) {
                    player.sendMessage("You need a tinderbox to light this.");
                    return true;
                }

                CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
                    @Override
                    public void execute(CycleEventContainer container) {
                        player.startAnimation(733);
                        boolean didwepass = false;

                        if (Misc.random(100) < (player.playerLevel[Player.playerFiremaking] + 1)) {
                            didwepass = true;
                        }

                        if (didwepass) {
                            if (objectId == 26252) {
                                player.getPlayerAssistant().movePlayer(3054, 4830, 0);
                            } else {
                                player.getPlayerAssistant().movePlayer(3024, 4833, 0);
                            }
                            player.getPA().addSkillXPMultiplied(25, Player.playerFiremaking, true);
                        } else {
                            player.sendMessage("You fail to pass the obstacle.");
                        }

                        container.stop();
                    }

                    @Override
                    public void onStopped() {
                    }
                }, 3);
                return true;

            case 26188:
            case 26574:
                Pickaxe pickaxe = Pickaxe.getBestPickaxe(player);
                if (pickaxe == null) {
                    player.sendMessage("You need a pickaxe to mine this vein.");
                    return true;
                }

                player.startAnimation(pickaxe.getAnimation());
                CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
                    @Override
                    public void execute(CycleEventContainer container) {
                        boolean didwepass = false;

                        if (Misc.random(100) < (player.playerLevel[Player.playerMining] + 1)) {
                            didwepass = true;
                        }

                        if (didwepass) {
                            if (objectId == 26188) {
                                player.getPlayerAssistant().movePlayer(3030, 4842, 0);
                            } else {
                                player.getPlayerAssistant().movePlayer(3048, 4831, 0);
                            }
                            player.getPA().addSkillXPMultiplied(25, Player.playerMining, true);
                        } else {
                            player.sendMessage("You fail to pass the obstacle.");
                        }

                        container.stop();
                    }

                    @Override
                    public void onStopped() {
                    }
                }, 3);
                return true;

            case 26253:
            case 26189:
                Hatchet hatchet = Hatchet.getBest(player);
                if (hatchet == null) {
                    player.sendMessage("You must have an axe to chop the tendrils down.");
                    return true;
                }

                player.startAnimation(hatchet.getAnimation());
                CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
                    @Override
                    public void execute(CycleEventContainer container) {
                        boolean didwepass = false;

                        if (Misc.random(100) < (player.playerLevel[Player.playerWoodcutting] + 1)) {
                            didwepass = true;
                        }

                        if (didwepass) {
                            if (objectId == 26253) {
                                player.getPlayerAssistant().movePlayer(3051, 4824, 0);
                            } else {
                                player.getPlayerAssistant().movePlayer(3048, 4821, 0);
                            }

                            player.getPA().addSkillXPMultiplied(25, Player.playerWoodcutting, true);
                        }

                        container.stop();
                    }

                    @Override
                    public void onStopped() {
                    }
                }, 3);
                return true;

            case 7147: // squeeze through gap
                player.getPlayerAssistant().movePlayer(3030, 4842, 0);
                return true;

            case 24975: // nature
                player.getPlayerAssistant().startTeleport(2395, 4841, 0, "modern", false);
                return true;

            case 24974: // cosmic
                player.getPlayerAssistant().startTeleport(2144, 4831, 0, "modern", false);
                return true;

            case 24971: // fire
                player.getPlayerAssistant().startTeleport(2585, 4836, 0, "modern", false);
                return true;

            case 24972: // earth
                player.getPlayerAssistant().startTeleport(2658, 4839, 0, "modern", false);
                return true;

            case 24973: // body
                player.getPlayerAssistant().startTeleport(2525, 4830, 0, "modern", false);
                return true;

            case 25379: // mind
                player.getPlayerAssistant().startTeleport(2786, 4834, 0, "modern", false);
                return true;

            case 25378: // air
                player.getPlayerAssistant().startTeleport(2844, 4837, 0, "modern", false);
                return true;

            case 25376: // water
                player.getPlayerAssistant().startTeleport(2722, 4833, 0, "modern", false);
                return true;

            case 25035: // death
                player.getPlayerAssistant().startTeleport(2205, 4834, 0, "modern", false);
                return true;

            case 25034: // law
                player.getPlayerAssistant().startTeleport(2464, 4830, 0, "modern", false);
                return true;

            case 24976: // chaos
                player.getPlayerAssistant().startTeleport(2274, 4842, 0, "modern", false);
                return true;

            case 25377: // soul
                player.getPlayerAssistant().startTeleport(2150, 3864, 0, "modern", false);
                return true;

            case 43848: // blood
                player.getPlayerAssistant().startTeleport(3231, 4826, 0, "modern", false);
                return true;

            case 27054: // entering abyssal sire from abyss
                player.getPA().movePlayer(3039, 4800, 0);
                return true;

            case 27055: // leaving abyssal sire to abyss
                player.getPA().movePlayer(3039, 4805, 0);
                return true;
        }

        return false;

        }
    }


