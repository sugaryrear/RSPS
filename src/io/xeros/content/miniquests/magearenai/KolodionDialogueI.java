package io.xeros.content.miniquests.magearenai;


import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.player.Player;

import static io.xeros.content.miniquests.magearenai.MageArenaI.startMageArenaIntro;

public class KolodionDialogueI extends DialogueBuilder {
    private final Player player;

    public KolodionDialogueI(Player player) {
        super(player);
        this.player = player;

        setNpcId(1603)
                .player("Hello there. What is this place?")
                .npc("I am the great Kolodion, master of battle magic, and this is my battle arena.",
                        "Top wizards travel from all over Gielinor to fight here.")
                .option(
                        new DialogueOption("Can I fight here?", p -> fightOption()),
                        new DialogueOption("What's the point of that?", p -> pointOption()),
                        new DialogueOption("No thanks.", p -> endOption())
                );
    }

    private void fightOption() {
        player.start(new DialogueBuilder(player).setNpcId(1603)
                .player("Can I fight here?")
                .npc("My arena is open to any high level wizard, but this is no game.",
                        "Many wizards fall in this arena, never to rise again.",
                        "If you're sure you want in?")
                .option(
                        new DialogueOption("Yes indeedy.", p -> acceptFight()),
                        new DialogueOption("No I don't.", p -> declineFight())
                )
        );
    }

    private void acceptFight() {
        player.start(new DialogueBuilder(player).setNpcId(1603)
                .player("Yes indeedy.")
                .npc("Good, good. You have a healthy sense of competition.",
                        "Remember, traveller - in my arena, hand-to-hand combat is useless.",
                        "Before I can accept you in, we must duel.")
                .option(
                        new DialogueOption("Okay, let's fight.", p -> {
                             MageArenaI.startMageArenaIntro(p);

                            CycleEventHandler.getSingleton().addEvent(p, new CycleEvent() {
                                @Override
                                public void execute(CycleEventContainer container) {
                                    new MageArenaI(p).enterAndStart();
                                   // System.out.println("here?");

                                    container.stop();
                                }
                            }, 2);
                        }),
                        new DialogueOption("No thanks.", p -> {
                            // just close / do nothing
                        })
                )
        );
    }
    private void declineFight() {
        player.start(new DialogueBuilder(player).setNpcId(1603)
                .player("No I don't.")
                .npc("Your loss.")
        );
    }

    private void pointOption() {
        player.start(new DialogueBuilder(player).setNpcId(1603)
                .player("What's the point of that?")
                .npc("We learn how to use our magic to its fullest and how to channel the forces of the cosmos...",
                        "But mainly, I just like blasting people into dust.")
                .option(
                        new DialogueOption("That's barbaric!", p -> fightOption()),
                        new DialogueOption("No thanks.", p -> endOption())
                )
        );
    }

    private void endOption() {
        // no-op
    }
}
