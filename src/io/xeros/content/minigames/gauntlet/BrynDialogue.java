package io.xeros.content.minigames.gauntlet;

import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.model.Npcs;
import io.xeros.model.entity.player.Player;

public class BrynDialogue extends DialogueBuilder {

    private static final int NPC = Npcs.BRYN;

    public BrynDialogue(Player player) {
        super(player);
        setNpcId(NPC);
        npc("What are you doing down here?");
        option(
                new DialogueOption("Could you explain this place to me again?", BrynDialogue::explainTheGauntlet),
                new DialogueOption("I'm thinking of giving the Gauntlet a go.", BrynDialogue::tryTheGauntlet)
        );
    }

    private static void explainTheGauntlet(Player player) {
        DialogueBuilder dialogue = new DialogueBuilder(player).setNpcId(NPC);
        dialogue.player("Could you explain this place to me again?");
        dialogue.npc("This here is the Gauntlet, the finest creation of the Amlodd clan.",
                "It was built years ago to help train Prifddinas' finest warriors and survivalists.");
        dialogue.player("Train?");
        dialogue.npc("That's right. The Gauntlet contains a range of deadly creatures formed from crystal.",
                "Defeating them is the key to victory, but it is no easy task.");
        dialogue.npc("This is because all participants start with nothing at hand beyond a few basic tools.");
        dialogue.player("But how do people fight without their gear?");
        dialogue.npc("Resources can be gathered throughout the dungeon. These can be used to create the weapons,",
                "armour, food and potions needed to survive.");
        dialogue.npc("Without any armour, those crystalline creatures can be real nasty.",
                "Any armour that you make down there will greatly reduce the damage they do to you.");
        dialogue.player("Okay, I think I follow... But I thought this was all about combat,",
                "not just gathering my own equipment.");
        dialogue.npc("That's right. Once you feel you're ready, or once we decide that you've spent long enough",
                "down there, you'll have to face the fearsome Crystalline Hunllef.");
        dialogue.player("And what makes it so dangerous, if it's just for training?");
        dialogue.npc("Once you go down there, there are only two ways out... You can make a break for the exit,",
                "or if you're bested in combat we'll send someone in for you.");
        dialogue.npc("The Gauntlet is not a safe environment, and teleports are blocked inside!",
                "If you die in there, any items stored at a gravestone will be lost!");
        dialogue.npc("Things can be a little unstable down there at times, too... Everything gets corrupted,",
                "and it might be a little frightening, but it makes for a good challenge.");
        dialogue.npc("The Corrupted Gauntlet can be accessed by rightclicking the entrance.");
        dialogue.npc("I think that covers it... Everything else, you'll have to work out for yourself while you're in there.");
        dialogue.player("Okay... I think I've got it.");
        dialogue.npc("You can always come back and ask me to go over things again.");
        player.start(dialogue);
    }

    private static void tryTheGauntlet(Player player) {
        DialogueBuilder dialogue = new DialogueBuilder(player).setNpcId(NPC);
        dialogue.player("I'm thinking of giving the Gauntlet a go.");
        dialogue.npc("You? Attempting the Gauntlet? If you say so!");
        player.start(dialogue);
    }
}
