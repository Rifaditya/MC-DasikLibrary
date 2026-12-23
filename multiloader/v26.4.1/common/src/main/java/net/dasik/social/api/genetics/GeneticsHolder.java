package net.dasik.social.api.genetics;

import net.dasik.social.api.annotation.DasikApiStatus;

/**
 * Duck interface injected into LivingEntity for genetics state tracking.
 */
@DasikApiStatus.Internal
public interface GeneticsHolder {
    EntityGenetics dasik$getGenetics();
    void dasik$setGenetics(EntityGenetics genetics);
}
