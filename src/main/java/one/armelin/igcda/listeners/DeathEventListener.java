package one.armelin.igcda.listeners;

import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.EntityEventSystem;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.modules.entity.component.DisplayNameComponent;
import com.hypixel.hytale.server.core.modules.entity.damage.Damage;
import com.hypixel.hytale.server.core.modules.entity.damage.DamageCause;
import com.hypixel.hytale.server.core.modules.entity.damage.event.KillFeedEvent;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import one.armelin.igcda.IGCDA;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class DeathEventListener extends EntityEventSystem<EntityStore, KillFeedEvent.Display> {

    public DeathEventListener() {
        super(KillFeedEvent.Display.class);
    }

    @Override
    public void handle(int index, ArchetypeChunk<EntityStore> chunk,
                       Store<EntityStore> store, CommandBuffer<EntityStore> buffer,
                       KillFeedEvent.Display event) {
        Ref<EntityStore> victimRef = chunk.getReferenceTo(index);
        PlayerRef playerRef = store.getComponent(victimRef, PlayerRef.getComponentType());

        String playerName = playerRef.getUsername();
        Damage.Source damageSource = event.getDamage().getSource();
        String deathCause;

        if(damageSource instanceof Damage.EnvironmentSource){
            deathCause = ((Damage.EnvironmentSource) damageSource).getType();
        }else if (damageSource instanceof Damage.EntitySource){
            deathCause = buffer.getComponent(((Damage.EntitySource) damageSource).getRef(), DisplayNameComponent.getComponentType()).getDisplayName().getAnsiMessage();
        } else {
            DamageCause damageCauseAsset = (DamageCause)DamageCause.getAssetMap().getAsset(event.getDamage().getDamageCauseIndex());
            String causeId = damageCauseAsset != null ? damageCauseAsset.getId().toLowerCase(Locale.ROOT) : "unknown";
            Message damageCauseMessage = Message.translation("server.general.damageCauses." + causeId);
            deathCause = damageCauseMessage.getAnsiMessage();
        }

        Map<String, Message> params = new HashMap<>();
        params.put("{playername}", Message.raw(playerName).color(IGCDA.config.colors.playerNameColor));
        params.put("{deathcause}", Message.raw(deathCause).color(IGCDA.config.colors.deathCauseColor));

        Message finalMessage = formatTemplate(
                IGCDA.config.texts.deathMessage,
                IGCDA.config.colors.messageColor,
                params
        );

        IGCDA.universe.sendMessage(finalMessage);
    }

    @Override
    public Query<EntityStore> getQuery() {
        return Query.any();
    }

    public static Message formatTemplate(String template, String baseColor, Map<String, Message> params) {
        Message result = Message.raw("");
        int currentPos = 0;

        while (currentPos < template. length()) {
            int nextPos = -1;
            String foundKey = null;

            for (String key : params.keySet()) {
                int pos = template.indexOf(key, currentPos);
                if (pos != -1 && (nextPos == -1 || pos < nextPos)) {
                    nextPos = pos;
                    foundKey = key;
                }
            }

            if (nextPos == -1) {
                String remaining = template.substring(currentPos);
                if (!remaining.isEmpty()) {
                    result.insert(Message.raw(remaining).color(baseColor));
                }
                break;
            }

            if (nextPos > currentPos) {
                result.insert(Message.raw(template.substring(currentPos, nextPos)).color(baseColor));
            }

            result.insert(params.get(foundKey));
            currentPos = nextPos + foundKey. length();
        }

        return result;
    }
}
