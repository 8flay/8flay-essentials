package dev.eightflay;

import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import java.util.*;

public class KillEffects {
    public static final Map<String, SimpleParticleType> TYPES = new LinkedHashMap<>();
    static {
        TYPES.put("Flammen", ParticleTypes.FLAME);
        TYPES.put("Seelenfeuer", ParticleTypes.SOUL_FIRE_FLAME);
        TYPES.put("Herzen", ParticleTypes.HEART);
        TYPES.put("Totem", ParticleTypes.TOTEM_OF_UNDYING);
        TYPES.put("Funken", ParticleTypes.ELECTRIC_SPARK);
        TYPES.put("End-Licht", ParticleTypes.END_ROD);
    }
    private record Hit(LivingEntity target, long time) {}
    private static final Map<Integer, Hit> HITS = new HashMap<>();

    static void hit(Entity e) {
        if (e instanceof LivingEntity l && !l.isDeadOrDying())
            HITS.put(e.getId(), new Hit(l, System.currentTimeMillis()));
    }

    static void tick(Minecraft mc) {
        if (mc.level == null) { HITS.clear(); return; }
        Iterator<Hit> it = HITS.values().iterator();
        while (it.hasNext()) {
            Hit h = it.next();
            if (h.target.level() != mc.level || System.currentTimeMillis() - h.time > 5000) it.remove();
            else if (h.target.isDeadOrDying()) { spawn(mc, h.target); it.remove(); }
        }
    }

    private static void spawn(Minecraft mc, LivingEntity e) {
        if (!Config.c.enabled) return;
        Random r = new Random();
        TYPES.forEach((name, type) -> {
            if (!Config.c.effects.contains(name)) return;
            for (int i = 0; i < 30; i++)
                mc.level.addParticle(type,
                        e.getX() + r.nextGaussian() * 0.3, e.getY() + r.nextDouble() * e.getBbHeight(), e.getZ() + r.nextGaussian() * 0.3,
                        r.nextGaussian() * 0.08, r.nextDouble() * 0.15, r.nextGaussian() * 0.08);
        });
    }
}
