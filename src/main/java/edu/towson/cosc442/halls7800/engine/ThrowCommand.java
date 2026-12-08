package edu.towson.cosc442.halls7800.engine;

import edu.towson.cosc442.halls7800.combat.Combat;
import edu.towson.cosc442.halls7800.effect.EffectManager;
import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.Player;
import edu.towson.cosc442.halls7800.item.Item;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.ThrownWeapon;
import edu.towson.cosc442.halls7800.world.LineOfSight;
import edu.towson.cosc442.halls7800.world.Position;
import java.util.List;

/**
 * Throws one missile from a pack slot at the nearest visible monster within range. The missile
 * lands under the target (or where its flight stopped) and can be picked up again.
 *
 * @param slot the pack slot index (0 = 'a')
 */
public record ThrowCommand(int slot) implements Command {

    @Override
    public String encode() {
        return "T:" + slot;
    }

    @Override
    public CommandResult execute(GameSession session) {
        Player player = session.player();
        Item item = player.inventory().get(slot);
        if (item == null) {
            return CommandResult.rejected("You don't have that item.");
        }
        if (!(item instanceof ThrownWeapon)
                && !(item instanceof Potion potion && (potion.kind() == Potion.Kind.POISON
                    || potion.kind() == Potion.Kind.CONFUSION || potion.kind() == Potion.Kind.BLINDNESS
                    || potion.kind() == Potion.Kind.LIQUID_FIRE))) {
            return CommandResult.rejected("That isn't made for throwing.");
        }
        Monster target = nearestTarget(session);
        if (target == null) {
            return CommandResult.rejected("There is nothing in range to throw at.");
        }
        List<Position> flight = LineOfSight.trajectory(session.floor(), player.position(), target.position(),
                ThrownWeapon.RANGE);
        Position landing = flight.isEmpty() ? player.position() : flight.get(flight.size() - 1);
        Item one = player.inventory().removeOne(item);
        if (one instanceof Potion potion) {
            if (potion.kind() == Potion.Kind.LIQUID_FIRE) {
                Hazards.ignite(session, landing);
            }
            if (landing.equals(target.position())) {
                target.alert();
                target.setLastKnownPlayerPosition(player.position());
                EffectType effect = switch (potion.kind()) {
                    case POISON -> EffectType.POISONED;
                    case CONFUSION -> EffectType.CONFUSED;
                    case BLINDNESS -> EffectType.BLINDED;
                    case LIQUID_FIRE -> EffectType.BURNING;
                    default -> throw new IllegalStateException("Unexpected thrown potion " + potion.kind());
                };
                int duration = switch (potion.kind()) {
                    case POISON -> 6;
                    case CONFUSION -> 8;
                    case BLINDNESS -> 10;
                    case LIQUID_FIRE -> 4;
                    default -> throw new IllegalStateException("Unexpected thrown potion " + potion.kind());
                };
                int magnitude = potion.kind() == Potion.Kind.POISON || potion.kind() == Potion.Kind.LIQUID_FIRE ? 2 : 0;
                EffectManager.Outcome outcome = target.applyEffect(effect, duration, magnitude);
                if (outcome == EffectManager.Outcome.APPLIED || outcome == EffectManager.Outcome.STACKED) {
                    session.identification().learn(potion.kind());
                    session.message("The potion shatters and " + target.subject() + " "
                            + target.verb("are") + " " + effect.adjective() + ".");
                } else {
                    session.message("The potion shatters, but " + target.object() + " is unaffected.");
                }
            } else {
                session.message("The potion falls short and shatters.");
            }
            return CommandResult.acted(player.actionCost());
        }
        ThrownWeapon missile = (ThrownWeapon) one;
        if (landing.equals(target.position())) {
            Combat.attackWith(session, player, target, missile.profile(player.accuracy()), true);
            session.placeItem(target.position(), missile);
        } else {
            session.placeItem(landing, one);
            session.message("The " + one.name(session.identification()) + " falls short.");
        }
        return CommandResult.acted(player.actionCost());
    }

    /**
     * @param session the game
     * @return the closest visible monster within throwing range with a clear line, or {@code null}
     */
    static Monster nearestTarget(GameSession session) {
        Position from = session.player().position();
        Monster best = null;
        int bestDistance = Integer.MAX_VALUE;
        for (Monster m : session.monsters()) {
            int d = from.distanceTo(m.position());
            if (d <= ThrownWeapon.RANGE && d < bestDistance && session.currentFloor().isVisible(m.position())
                    && LineOfSight.isClear(session.floor(), from, m.position())) {
                best = m;
                bestDistance = d;
            }
        }
        return best;
    }
}
