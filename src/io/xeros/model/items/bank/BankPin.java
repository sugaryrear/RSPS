package io.xeros.model.items.bank;

import java.util.Calendar;
import java.util.GregorianCalendar;

import io.xeros.model.Items;
import io.xeros.model.entity.player.Player;
import io.xeros.util.Misc;

/**
 * Classic 4-digit bank PIN pad (interface 7424 / settings 14924).
 */
public class BankPin {

	public int recovery_Delay = 3;

	private final Player player;

    public int allowTimer = 2000000;

	private final int[] bankPins = {0, 1, 2, 3, 4, 5, 6, 7, 8, 9};
	private final int[] stringIds = {14883, 14884, 14885, 14886, 14887, 14888, 14889, 14890, 14891, 14892};
	private final int[] actionButtons = {58025, 58026, 58027, 58028, 58029, 58030, 58031, 58032, 58033, 58034};

	private int firstPin;
	private int secondPin;
	private int thirdPin;
	private int fourthPin;

	private boolean locked = true;
	private PinState pinState;
	private long unlockDelay;
	private long cancellationDelay = -1;

	public BankPin(Player player) {
		this.player = player;

	}

	public enum PinState {
		CREATE_NEW, UNLOCK, CANCEL_PIN, CANCEL_REQUEST
	}


	public int currentDate() {
		Calendar cal = new GregorianCalendar();
		int day = cal.get(Calendar.DAY_OF_MONTH);
		int month = cal.get(Calendar.MONTH) + 1;
		int year = cal.get(Calendar.YEAR);
		return year * 10000 + month * 100 + day;
	}

	public int dateExpired() {
		return player.pinDeleteDateRequested = dateRequested() + recovery_Delay;
	}
    public int dateRequested() {
        Calendar cal = new GregorianCalendar();
        int day = cal.get(Calendar.DAY_OF_MONTH);
        int month = cal.get(Calendar.MONTH);
        int year = cal.get(Calendar.YEAR);
        return player.pinDeleteDateRequested = year * 10000 + month * 100 + day;
    }
	public void closeBankPin() {
        firstPin = secondPin = thirdPin = fourthPin = player.playerBankPin = 0;
		falseButtons();
		player.getPA().closeAllWindows();
	}

	public void pinSettingFrames() {
		int[] pinSendFrames = {15075, 15080, 15110, 15171, 15076, 15176, 15104, 15082, 15079};
		for (int j = 0; j < pinSendFrames.length; j++) {
			player.getPA().sendFrame126("", pinSendFrames[j]);
		}
		player.getPA().sendFrame126("Welcome to our bank", 15038);
		player.getPA().sendFrame126("recovery system.", 15039);
		player.getPA().sendFrame126("Remember, it's important", 15040);
		player.getPA().sendFrame126("to change your recovery", 15041);
		player.getPA().sendFrame126("pin and password", 15042);
		player.getPA().sendFrame126("every 1-3 months", 15043);
		if (!player.hasBankpin) {
			player.getPA().sendFrame126("Set a Bank Pin", 15078);
			player.getPA().sendFrame126("No PIN Set", 15105);
		} else {
			player.getPA().sendFrame126("Delete your PIN", 15078);
			if (player.requestPinDelete) {
				player.getPA().sendFrame126("Pending delete", 15105);
			} else {
				player.getPA().sendFrame126("Has Bank PIN", 15105);
			}
		}
		player.getPA().sendFrame126(recovery_Delay + " days", 15107);
	}

	public void bankPinSettings() {
		pinSettingFrames();
		player.getPA().showInterface(14924);
	}

	public void openInterface() {
		bankPinSettings();
	}

	public void open(int state) {
		switch (state) {
			case 1:
				pinState = PinState.CREATE_NEW;
				openPin();
				break;
			case 2:
				pinState = PinState.UNLOCK;
				openPin();
				break;
			case 3:
				pinState = PinState.CANCEL_PIN;
				bankPinSettings();
				break;
			case 4:
				pinState = PinState.CANCEL_REQUEST;
				bankPinSettings();
				break;
			default:
				openPin();
				break;
		}
	}

	private void resetBankNumbers() {
		firstPin = secondPin = thirdPin = fourthPin = -1;
		player.firstPin = player.secondPin = player.thirdPin = player.fourthPin = -1;
	}

    public boolean resetBankPin() {
        resetBankNumbers();
        falseButtons();
        player.getPA().closeAllWindows();
        return player.hasBankpin = false;
    }
    public void bankPinEnter(int button) {
        if (allowTimer > 0 && allowTimer <= 300000) {
            int time = allowTimer / 6000;
            if (time >= 2) {
                player
                        .sendMessage(
                                "Please wait "
                                        + time
                                        + " minutes before attempting your bank pin again.");
            } else if (time == 1) {
                player
                        .sendMessage(
                                "Please wait "
                                        + time
                                        + " minute before attempting your bank pin again.");
            } else if (time <= 0) {
                player
                        .sendMessage(
                                "Please wait less "
                                        + "than a minute before attempting your bank pin again.");
            }
            return;
        }
        sendPins();
        if (!player.firstPinEnter) {
            handleButtonOne(button);
        } else if (!player.secondPinEnter) {
            handleButtonTwo(button);
        } else if (!player.thirdPinEnter) {
            handleButtonThree(button);
        } else if (!player.fourthPinEnter) {
            handleButtonFour(button);
        }
    }

    public void openPin() {
        if (player.enterdBankpin) {
            player.getItems().openUpBank();
            return;
        }
        randomizeNumbers();
        player.getPA().sendString("First click the FIRST digit",
                15313);
        player.getPA().sendString("", 14923);
        int pinSendFrames[] = { 14913, 14914, 14915, 14916 };
        for (int j = 0; j < 4; j++) {
            player.getPA().sendString("?", pinSendFrames[j]);
        }
        player.getPA().showInterface(7424);
        sendPins();
    }
	private void sendPins() {
		if (player.enterdBankpin && player.hasBankpin) {
			return;
		}
		for (int i = 0; i < bankPins.length; i++) {
			player.getPA().sendFrame126("" + bankPins[i], stringIds[i]);
		}
	}


    private int[] getBankPins() {
        return bankPins;
    }

    private int[] getActionButtons() {
        return actionButtons;
    }
    private void handleButtonOne(int button) {
        player.getPA().sendString("Now click the SECOND digit",
                15313);
        player.getPA().sendString("*", 14913);
        for (int i = 0; i < getActionButtons().length; i++) {
            if (getActionButtons()[i] == button) {
                firstPin = getBankPins()[i];
            }
        }
        player.firstPinEnter = true;
        randomizeNumbers();
    }

    private void handleButtonTwo(int button) {
        player.getPA().sendString("Now click the THIRD digit",
                15313);
        player.getPA().sendString("*", 14914);
        for (int i = 0; i < getActionButtons().length; i++) {
            if (getActionButtons()[i] == button) {
                secondPin = getBankPins()[i];
            }
        }
        player.secondPinEnter = true;
        randomizeNumbers();
    }

    private void handleButtonThree(int button) {
        player.getPA().sendString("Now click the LAST digit",
                15313);
        player.getPA().sendString("*", 14915);
        for (int i = 0; i < getActionButtons().length; i++) {
            if (getActionButtons()[i] == button) {
                thirdPin = getBankPins()[i];
            }
        }
        player.thirdPinEnter = true;
        randomizeNumbers();
    }

    private boolean falseButtons() {
        return player.fourthPinEnter = player.thirdPinEnter = player.secondPinEnter = player.firstPinEnter = false;
    }

    private void handleButtonFour(int button) {
        if (player.enterdBankpin) {
            player.getItems().openUpBank();
            return;
        }
        player.getPA().sendString("*", 14916);
        for (int i = 0; i < getActionButtons().length; i++) {
            if (getActionButtons()[i] == button) {
                fourthPin = getBankPins()[i];
            }
        }
        player.fourthPinEnter = true;
        if (!player.hasBankpin) {
            player.firstPin = player.bankPin1 = firstPin;
            player.secondPin = player.bankPin2 = secondPin;
            player.thirdPin = player.bankPin3 = thirdPin;
            player.fourthPin = player.bankPin4 = fourthPin;
            player.hasBankpin = player.enterdBankpin = true;
            player.sendMessage(
                    "You have just created a bank pin.");
            player.sendMessage(
                    "Your new Bank PIN is: " + firstPin + " - " + secondPin
                            + " - " + thirdPin + " - " + fourthPin);
            if(!player.firsttimepin){
                player.firsttimepin=true;
                player.getItems().addItemUnderAnyCircumstance(Items.BONUS_XP_SCROLL, 1);
                player.sendMessage("You receive a @blu@Double xp scroll@bla@ for setting up a bank pin for the first time.");
            }

        }

        int one = firstPin, two = secondPin, three = thirdPin, four = fourthPin;
        if (player.bankPin1 == one && player.bankPin2 == two
                && player.bankPin3 == three && player.bankPin4 == four) {
            falseButtons();
            player.getPA().closeAllWindows();
            player.enterdBankpin = true;
            player.playerBankPin = 15000;
            player.getItems().openUpBank();

        } else {
            player.attemptsRemaining--;
            if (player.attemptsRemaining <= 0) {
                allowTimer = 30000;
            }
            if (player.attemptsRemaining == -1) {
                player.attemptsRemaining = 3;
                allowTimer = 2000000;
            }
            if (player.attemptsRemaining > 1) {
                player.sendMessage(
                        "Invalid pin. You have " + player.attemptsRemaining
                                + " attempts remaining.");
            } else if (player.attemptsRemaining == 1) {
                player.sendMessage(
                        "Invalid pin. You have " + player.attemptsRemaining
                                + " attempt remaining.");
            } else if (player.attemptsRemaining <= 0) {
                player
                        .sendMessage(
                                "Invalid pin. You must wait 5 minutes before attempting again.");
            }
            player.getPA().closeAllWindows();
            falseButtons();
        }
    }

    private void randomizeNumbers() {
        int i = Misc.random(4);
        if (i == player.lastPinSettings) {
            i = player.lastPinSettings == 0 ? player.lastPinSettings
                    : player.lastPinSettings;
        }
        switch (i) {
            case 0:
                bankPins[0] = 1;
                bankPins[1] = 7;
                bankPins[2] = 0;
                bankPins[3] = 8;
                bankPins[4] = 4;
                bankPins[5] = 6;
                bankPins[6] = 5;
                bankPins[7] = 9;
                bankPins[8] = 3;
                bankPins[9] = 2;
                break;

            case 1:
                bankPins[0] = 5;
                bankPins[1] = 4;
                bankPins[2] = 3;
                bankPins[3] = 7;
                bankPins[4] = 8;
                bankPins[5] = 6;
                bankPins[6] = 9;
                bankPins[7] = 2;
                bankPins[8] = 1;
                bankPins[9] = 0;
                break;

            case 2:
                bankPins[0] = 4;
                bankPins[1] = 7;
                bankPins[2] = 6;
                bankPins[3] = 5;
                bankPins[4] = 2;
                bankPins[5] = 3;
                bankPins[6] = 1;
                bankPins[7] = 8;
                bankPins[8] = 9;
                bankPins[9] = 0;
                break;

            case 3:
                bankPins[0] = 9;
                bankPins[1] = 4;
                bankPins[2] = 2;
                bankPins[3] = 7;
                bankPins[4] = 8;
                bankPins[5] = 6;
                bankPins[6] = 0;
                bankPins[7] = 3;
                bankPins[8] = 1;
                bankPins[9] = 5;
                break;
        }
        player.lastPinSettings = i;
        sendPins();
    }


	public void requestPinDelete() {
		if (player.hasBankpin && !player.requestPinDelete) {
			player.requestPinDelete = true;
			dateRequested();
			dateExpired();
			player.sendMessage("[Notice] A PIN delete has been requested. Your PIN will be deleted in "
					+ recovery_Delay + " days.");
			player.sendMessage("To cancel this change just type in the correct PIN.");
		} else if (player.requestPinDelete) {
			player.sendMessage("[Notice] Your PIN is already pending deletion. Please wait the entire "
					+ recovery_Delay + " days.");
			player.getPA().closeAllWindows();
		}
	}


	public boolean hasBankPin() {
		return player.hasBankpin;
	}

	public boolean requiresUnlock() {
		//return hasBankPin() && locked && player.isRequiresPinUnlock() && !player.enterdBankpin;
        return false;
	}

	public String getPin() {
		if (!player.hasBankpin) {
			return "";
		}
		return "" + player.bankPin1 + player.bankPin2 + player.bankPin3 + player.bankPin4;
	}

	public void setPin(String pin) {
		if (pin == null || pin.isEmpty() || pin.equals("null")) {
			return;
		}
		String digits = pin.replaceAll("[^0-9]", "");
		if (digits.length() >= 4) {
			player.bankPin1 = Character.getNumericValue(digits.charAt(0));
			player.bankPin2 = Character.getNumericValue(digits.charAt(1));
			player.bankPin3 = Character.getNumericValue(digits.charAt(2));
			player.bankPin4 = Character.getNumericValue(digits.charAt(3));
			player.hasBankpin = true;
			locked = true;
		}
	}

	private void syncHasPinFromDigits() {
		if (player.hasBankpin) {
			locked = !player.enterdBankpin;
		}
	}






}
