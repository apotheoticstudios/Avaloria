package io.github.soldierdonkey2.avaloria.bossprogression;

import com.google.gson.JsonObject;
import io.github.soldierdonkey2.avaloria.Avaloria;
import net.minecraft.advancements.critereon.AbstractCriterionTriggerInstance;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.advancements.critereon.SerializationContext;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.GsonHelper;

/**
 * Criterion `avaloria:boss_killed` with condition `entity`: met when {@link KillRecords} credits the
 * player with killing that entity type. The kill record advancements `avaloria:beat_*` use it.
 */
public final class BossKilledTrigger extends SimpleCriterionTrigger<BossKilledTrigger.Instance> {
    public static final ResourceLocation ID = new ResourceLocation(Avaloria.MOD_ID, "boss_killed");
    public static BossKilledTrigger INSTANCE;

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    @Override
    protected Instance createInstance(JsonObject json, ContextAwarePredicate player, DeserializationContext context) {
        return new Instance(player, new ResourceLocation(GsonHelper.getAsString(json, "entity")));
    }

    public void trigger(ServerPlayer player, ResourceLocation entity) {
        trigger(player, instance -> instance.entity().equals(entity));
    }

    public static final class Instance extends AbstractCriterionTriggerInstance {
        private final ResourceLocation entity;

        public Instance(ContextAwarePredicate player, ResourceLocation entity) {
            super(ID, player);
            this.entity = entity;
        }

        public ResourceLocation entity() {
            return entity;
        }

        @Override
        public JsonObject serializeToJson(SerializationContext context) {
            JsonObject json = super.serializeToJson(context);
            json.addProperty("entity", entity.toString());
            return json;
        }
    }
}
