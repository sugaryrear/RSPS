package io.xeros.content.commands.owner;

import io.xeros.content.commands.Command;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;

import java.util.Optional;

/**
 * Force all outgoing hits to a fixed damage value or a random range.
 *
 * Usage:
 *   ::alwayshit 50       -> always hit 50 (fixed)
 *   ::alwayshit 30-35    -> each hit rolls a random value in [30, 35]
 *   ::alwayshit off      -> disable
 *   ::alwayshit          -> disable
 */
public class Alwayshit extends Command {

    @Override
    public void execute(Player c, String commandName, String input) {
        if (input == null || input.isBlank() || input.equalsIgnoreCase("off")) {
            clear(c);
         //   c.sendMessage("Always-hit disabled.");
            return;
        }

        // NOTE: the dispatcher only hands us the first token, so we use '-' like ::addrights does.
        String[] parts = input.trim().split("-");
        try {
            if (parts.length == 1) {
                int amount = Integer.parseInt(parts[0].trim());
                if (amount < 0) {
                    clear(c);
                  //  c.sendMessage("Always-hit disabled.");
                    return;
                }
                c.alwaysHit    = amount;
                c.alwaysHitMax = amount;
            //    c.sendMessage("Always-hit set to fixed " + amount + ".");
            } else if (parts.length == 2) {
                int a = Integer.parseInt(parts[0].trim());
                int b = Integer.parseInt(parts[1].trim());
                if (a < 0 || b < 0) {
                    clear(c);
                 //  c.sendMessage("Always-hit disabled.");
                    return;
                }
                int min = Math.min(a, b);
                int max = Math.max(a, b);
                c.alwaysHit    = min;
                c.alwaysHitMax = max;
              //  c.sendMessage("Always-hit set to random " + min + "-" + max + ".");
            } else {
             //   c.sendMessage("Usage: ::alwayshit <amount> | ::alwayshit <min>-<max> | ::alwayshit off");
            }
        } catch (NumberFormatException e) {
     //       c.sendMessage("Usage: ::alwayshit <amount> | ::alwayshit <min>-<max> | ::alwayshit off");
        }
    }

    private static void clear(Player c) {
        c.alwaysHit    = -1;
        c.alwaysHitMax = -1;
    }

    @Override
    public boolean hasPrivilege(Player player) {
        return Right.GAME_DEVELOPER.isOrInherits(player);
    }

    @Override
    public Optional<String> getDescription() {
        return Optional.of("Force all hits to a fixed or random range of damage");
    }

    @Override
    public Optional<String> getParameter() {
        return Optional.of("amount | min-max");
    }
}