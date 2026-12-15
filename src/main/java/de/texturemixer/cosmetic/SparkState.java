package de.texturemixer.cosmetic;

import net.minecraft.client.renderer.entity.state.EntityRenderState;

/** Render-Zustand des Funkenhasen: ageInTicks (aus EntityRenderState) treibt alle Animationen, left = Seite. */
public final class SparkState extends EntityRenderState {
    public boolean left;
}
