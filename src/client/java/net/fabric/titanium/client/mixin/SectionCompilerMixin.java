package net.fabric.titanium.client.mixin;

import net.fabric.titanium.rendering.chunk.CompileStats;
import net.minecraft.client.renderer.chunk.SectionCompiler;
import net.minecraft.core.SectionPos;
import net.minecraft.client.renderer.chunk.RenderSectionRegion;
import com.mojang.blaze3d.vertex.VertexSorting;
import net.minecraft.client.renderer.SectionBufferBuilderPack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SectionCompiler.class)
public class SectionCompilerMixin {
    @Unique
    private long titanium$startTime;

    @Inject(at = @At("HEAD"), method = "compile")
    private void titanium$onCompileStart(SectionPos sectionPos, RenderSectionRegion region,
                                          VertexSorting sorting, SectionBufferBuilderPack pack,
                                          CallbackInfoReturnable<SectionCompiler.Results> cir) {
        titanium$startTime = System.nanoTime();
    }

    @Inject(at = @At("RETURN"), method = "compile")
    private void titanium$onCompileEnd(SectionPos sectionPos, RenderSectionRegion region,
                                        VertexSorting sorting, SectionBufferBuilderPack pack,
                                        CallbackInfoReturnable<SectionCompiler.Results> cir) {
        long elapsed = System.nanoTime() - titanium$startTime;
        CompileStats.get().recordCompile(elapsed);
    }
}
