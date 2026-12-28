package io.xeros.model.entity.player.packets;

import io.xeros.content.achievement.Achievements;
import io.xeros.model.entity.player.PacketType;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;
import io.xeros.util.Misc;

/**
 * Change appearance
 **/
public class ChangeAppearance implements PacketType {
	private static final int APPEARANCE_CHANGE_FEE = 1_000;

//this is all just for the "generate random appearance at start"
	private static final int[][] MALE_VALUES = {
			{ 0, 8 }, // head
			{ 10, 17 }, // jaw
			{ 18, 25 }, // torso
			{ 26, 31 }, // arms
			{ 33, 34 }, // hands
			{ 36, 40 }, // legs
			{ 42, 43 }, // feet
	};

	private static final int[][] FEMALE_VALUES = {
			{ 45, 54 }, // head
			{ 81, 82 }, // jaw (only 81)
			{ 56, 60 }, // torso
			{ 61, 65 }, // arms
			{ 67, 68 }, // hands
			{ 70, 77 }, // legs
			{ 79, 80 }, // feet
	};

	private static final int[][] ALLOWED_COLORS = {
			{ 0, 24 }, // hair color
			{ 0, 28 }, // torso color
			{ 0, 28 }, // legs color
			{ 0, 5 }, // feet color
			{ 0, 18 } // skin color
	};

	public static int getRandomValue(boolean male, int valueIdx) {
		int[][] values = male ? MALE_VALUES : FEMALE_VALUES;
		int[] category = values[valueIdx];
		int minimumVal = category[0];
		int maximumVal = category[1] - 1;
		return Misc.random(minimumVal, maximumVal);
	}

	public static int getRandomColor(int colorIdx) {
		int[][] values = ALLOWED_COLORS;
		int[] category = values[colorIdx];
		int minimumVal = category[0];
		int maximumVal = category[1] - 1;

		int randomColor = Misc.random(minimumVal, maximumVal);
		if (colorIdx == 4 && (randomColor == 8 || randomColor == 9 || randomColor == 10))
			return getRandomColor(colorIdx);

		return randomColor;
	}

	public static void generateRandomAppearance(Player player) {
		boolean isMale = true;
		player.playerAppearance[0] = isMale ? 0 : 1; // gender
		player.playerAppearance[1] = getRandomValue(isMale, 0); // head
		player.playerAppearance[7] = isMale ? getRandomValue(true, 1) : -1; // jaw
		player.playerAppearance[2] = getRandomValue(isMale, 2);// Torso
		player.playerAppearance[3] = getRandomValue(isMale, 3); // arms
		player.playerAppearance[4] = getRandomValue(isMale, 4); // hands
		player.playerAppearance[5] = getRandomValue(isMale, 5); // legs
		player.playerAppearance[6] = getRandomValue(isMale, 6); // feet

		player.playerAppearance[8] = getRandomColor(0); // hair colour
		player.playerAppearance[9] = getRandomColor(1); // torso colour
		player.playerAppearance[10] = getRandomColor(2); // legs colour
		player.playerAppearance[11] = getRandomColor(3); // feet colour
		player.playerAppearance[12] = getRandomColor(4); // skin colour
	}
	@Override
	public void processPacket(Player c, int packetType, int packetSize) {

		c.interruptActions();

		int gender = c.getInStream().readUnsignedByte();
		int head   = c.getInStream().readUnsignedByte();
		int jaw    = c.getInStream().readUnsignedByte();
		int torso  = c.getInStream().readUnsignedByte();
		int arms   = c.getInStream().readUnsignedByte();
		int hands  = c.getInStream().readUnsignedByte();
		int legs   = c.getInStream().readUnsignedByte();
		int feet   = c.getInStream().readUnsignedByte();
		//System.out.println("jaw: "+jaw);

		int hairColour = c.getInStream().readUnsignedByte();
		int torsoColour = c.getInStream().readUnsignedByte();
		int legsColour = c.getInStream().readUnsignedByte();
		int feetColour = c.getInStream().readUnsignedByte();
		int skinColour = c.getInStream().readUnsignedByte();
//the 14th one is same as 8th one
        //16 is red
		if (c.canChangeAppearance) {
			System.out.println("sk: "+skinColour);
//			{ 4550, 4537, 5681, 5673, 5790, 6806, 8076, 4574, 0, 12821, 100 , 20165,
//					43678, 16895 ,28416 ,12231 ,947 ,60359, 32433}}; // SKIN
			if (skinColour == 9 && !c.getAchievements().isComplete(Achievements.Achievement.ARAXXOR_VETERAN)) {
				//green color (you see how green skin skin 12821 is the 9th item in the array? it starts from 0 (4550) and ends at 18 (32443)


				c.sendMessage("You must complete the @blu@Araxxor Veteran@bla@ achievement to use this skin color.");
				return;
			}
			if (skinColour == 12 && !c.getAchievements().isComplete(Achievements.Achievement.NEX_VETERAN)) {
				c.sendMessage("You must complete the @blu@Nex Veteran@bla@ achievement to use this skin color.");
				return;
			}
            if (skinColour == 17 && !c.getAchievements().isComplete(Achievements.Achievement.CHAMBERS_OF_XERIC_GRANDMASTER)) {
                c.sendMessage("You must complete the @blu@Chambers of Xeric Grandmaster@bla@ achievement to use this skin color.");
                return;
            }
			if (skinColour == 18 && !c.getRights().isOrInherits(Right.EXTREME_DONATOR)) {//cyan color
				c.sendMessage("You must be at least an @cya@Extreme Donator@bla@ to use this skin color.");
				return;
			}
			if (skinColour == 16 && !c.getRights().isOrInherits(Right.DONATOR)) {//red

				c.sendMessage("You must be at least a @red@Donator@bla@ to use this skin color.");
				return;
			}

			if (c.isCompletedTutorial()) {
				if (!c.getItems().playerHasItem(995, APPEARANCE_CHANGE_FEE)) {
					c.sendMessage("You need 1,000 coins to change your appearance.");
					return;
				}
				c.getItems().deleteItem(995, APPEARANCE_CHANGE_FEE);
			}


			c.playerAppearance[0] = gender; // gender
			c.playerAppearance[6] = feet; // feet
			c.playerAppearance[7] = jaw; // beard
			c.playerAppearance[8] = hairColour; // hair colour
			c.playerAppearance[9] = torsoColour; // torso colour
			c.playerAppearance[10] = legsColour; // legs colour
			c.playerAppearance[11] = feetColour; // feet colour
			c.playerAppearance[12] = skinColour; // skin colour
			if (head < 0) // head
				c.playerAppearance[1] = head + 256;
			else
				c.playerAppearance[1] = head;
			if (torso < 0)
				c.playerAppearance[2] = torso + 256;
			else
				c.playerAppearance[2] = torso;
			if (arms < 0)
				c.playerAppearance[3] = arms + 256;
			else
				c.playerAppearance[3] = arms;
			if (hands < 0)
				c.playerAppearance[4] = hands + 256;
			else
				c.playerAppearance[4] = hands;
			if (legs < 0)
				c.playerAppearance[5] = legs + 256;
			else
				c.playerAppearance[5] = legs;
			//System.out.println("jaw apperance: "+c.playerAppearance[7]);
			c.getPA().removeAllWindows();
			c.getPA().requestUpdates();
			c.canChangeAppearance = false;

			if (!c.isCompletedTutorial()) {
				c.getModeSelection().openInterface();
			}

		}
	}

}
