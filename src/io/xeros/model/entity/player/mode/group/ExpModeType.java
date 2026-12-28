package io.xeros.model.entity.player.mode.group;


public enum ExpModeType {

    OneTimes,
    TwoTimes,
    FiveTimes,
    TenTimes,
    TwentyFiveTimes,
    EightyTimes,
    FiftyTimes,
    OneHundredTimes;

    public int getProgressionValue() {
        switch (this) {
            case OneTimes:
                return 1;
            case TwoTimes:
                return 2;
            case FiveTimes:
                return 5;
            case TenTimes:
                return 10;
            case TwentyFiveTimes:
                return 25;
            case FiftyTimes:
                return 50;
            case EightyTimes:
                return 80;
            case OneHundredTimes:
                return 100;
            default:
                throw new IllegalStateException("No progression value defined for " + this);
        }
    }

    public boolean canChangeUpFrom(ExpModeType current) {
        return getProgressionValue() > current.getProgressionValue();
    }

    public double getExperienceRate() {
        switch (this) {
            case TwoTimes:
                return 2d;
            case FiveTimes:
                return 5d;
            case TenTimes:
                return 10d;
            case OneTimes://lets make EVERYONE 5x.
                return 1d;
            case FiftyTimes:
                return 50d;
            case OneHundredTimes:
                return 100d;
            default:
                throw new IllegalStateException("No xp rate defined for " + this);
        }
    }


    public String getFormattedName() {
        switch (this) {
            case OneTimes:
                return "1x";
            case TwoTimes:
                return "2x";
            case FiveTimes:
                return "5x";
            case TenTimes:
                return "10x";
            case TwentyFiveTimes:
                return "25x";
            case EightyTimes:
                return "80x";
            case FiftyTimes:
                return "50x";
            case OneHundredTimes:
                return "100x";
            default:
                throw new IllegalStateException("No format option for: " + this);
        }
    }

}
