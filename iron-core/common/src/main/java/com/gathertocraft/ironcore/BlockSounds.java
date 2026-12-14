package com.gathertocraft.ironcore;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Plays a block's break/place sounds across the 26.4 sound-set change. */
public final class BlockSounds {
  private BlockSounds() {}

  public static void playBreak(Level level, BlockPos pos, BlockState state) {
    /*? if >=26.4 { */
    var sounds = state.getSounds(level);
    sounds
        .breakSound()
        .ifPresent(
            sound ->
                level.playSound(
                    null, pos, sound.value(), SoundSource.BLOCKS, sounds.volume(), sounds.pitch()));
    /*?} */
    /*? if <26.4 { */
    /*level.playSound(
        null,
        pos,
        state.getSoundType().getBreakSound(),
        SoundSource.BLOCKS,
        state.getSoundType().getVolume(),
        state.getSoundType().getPitch());
    */
    /*?} */
  }

  public static void playPlace(Level level, BlockPos pos, BlockState state) {
    /*? if >=26.4 { */
    var sounds = state.getSounds(level);
    sounds
        .placeSound()
        .ifPresent(
            sound ->
                level.playSound(
                    null, pos, sound.value(), SoundSource.BLOCKS, sounds.volume(), sounds.pitch()));
    /*?} */
    /*? if <26.4 { */
    /*level.playSound(
        null,
        pos,
        state.getSoundType().getPlaceSound(),
        SoundSource.BLOCKS,
        state.getSoundType().getVolume(),
        state.getSoundType().getPitch());
    */
    /*?} */
  }
}
