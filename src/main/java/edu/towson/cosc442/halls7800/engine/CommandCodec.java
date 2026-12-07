package edu.towson.cosc442.halls7800.engine;

import edu.towson.cosc442.halls7800.progression.Perk;
import edu.towson.cosc442.halls7800.world.Direction;

/**
 * Converts recorded tokens back into actions. A run recording is a list of tokens, one per player
 * action, in the order they happened.
 *
 * <p>Timed commands use the token from {@link Command#encode()}. Instant menu actions, which
 * are not commands, use these tokens:
 * <ul>
 *   <li>{@code BUY:n} / {@code SELL:n} — shop purchase or sale</li>
 *   <li>{@code PERK:NAME} — perk choice</li>
 *   <li>{@code SHOP:CLOSE} — leaving the shop screen</li>
 * </ul>
 */
public final class CommandCodec {

    private CommandCodec() {
    }

    /**
     * Decodes a timed-command token or validates a menu-action token.
     *
     * @param token a recorded action token
     * @return the command, or {@code null} if the token is a valid menu action
     * @throws IllegalArgumentException if the token is malformed
     */
    public static Command decode(String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("Malformed token: token cannot be null or blank");
        }

        String[] parts = token.trim().split(":", 2);
        String code = parts[0];
        String arg = parts.length > 1 ? parts[1] : null;

        try {
            return switch (code) {
                case "M" -> new MoveCommand(Direction.valueOf(arg));
                case "W" -> {
                    requireNoArgument(arg);
                    yield new WaitCommand();
                }
                case "F" -> {
                    requireNoArgument(arg);
                    yield new SearchCommand();
                }
                case "G" -> {
                    requireNoArgument(arg);
                    yield new PickUpCommand();
                }
                case "S" -> {
                    if (!"D".equals(arg) && !"U".equals(arg)) {
                        throw new IllegalArgumentException("Invalid stairs direction");
                    }
                    yield "D".equals(arg) ? StairsCommand.descend() : StairsCommand.ascend();
                }
                case "X" -> new CloseDoorCommand("*".equals(arg) ? null : Direction.valueOf(arg));
                case "R" -> new DropCommand(Integer.parseInt(arg));
                case "U" -> new UseItemCommand(Integer.parseInt(arg));
                case "T" -> new ThrowCommand(Integer.parseInt(arg));
                case "BUY", "SELL" -> {
                    int index = Integer.parseInt(arg);
                    if (index < 0) {
                        throw new IllegalArgumentException("Invalid inventory index");
                    }
                    yield null;
                }
                case "PERK" -> {
                    Perk.valueOf(arg);
                    yield null;
                }
                case "SHOP" -> {
                    if (!"CLOSE".equals(arg)) {
                        throw new IllegalArgumentException("Invalid shop action");
                    }
                    yield null;
                }
                default -> throw new IllegalArgumentException("Unknown token '" + token + "'");
            };
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("Malformed token '" + token + "'", e);
        }
    }

    private static void requireNoArgument(String arg) {
        if (arg != null) {
            throw new IllegalArgumentException("Unexpected token argument");
        }
    }

    /**
     * Applies one recorded token to a session: submits it if it is a command, or performs the
     * menu action it names.
     *
     * @param session the game
     * @param token the recorded token
     */
    public static void apply(GameSession session, String token) {
        Command command = decode(token);
        if (command != null) {
            session.submit(command);
            return;
        }
        String[] parts = token.trim().split(":", 2);
        switch (parts[0]) {
            case "BUY" -> session.buy(Integer.parseInt(parts[1]));
            case "SELL" -> session.sell(Integer.parseInt(parts[1]));
            case "PERK" -> session.choosePerk(Perk.valueOf(parts[1]));
            case "SHOP" -> session.closeShop();
            default -> throw new IllegalArgumentException("Unknown token '" + token + "'");
        }
    }
}