package com.cawfee83.mad_core.audio;

import net.minecraft.sounds.SoundSource;

/** Shared by server broadcasts and client-local worker sounds. */
public final class WorkerAudio {
    private WorkerAudio() {}

    /** Speech, whistles and effort cues only. Keep tool and animal sounds separate. */
    public static final SoundSource VOICE = SoundSource.VOICE;
}
