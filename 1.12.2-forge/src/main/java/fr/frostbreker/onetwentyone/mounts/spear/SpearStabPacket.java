package fr.frostbreker.onetwentyone.mounts.spear;

import com.github.bsideup.jabel.Desugar;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.PacketBuffer;

/** The player clicked with a spear. */
@Desugar
public record SpearStabPacket() {
    public static void encode(SpearStabPacket packet, PacketBuffer buf) {
    }

    public static SpearStabPacket decode(PacketBuffer buf) {
        return new SpearStabPacket();
    }

    public static void handle(SpearStabPacket packet, EntityPlayerMP player) {
        SpearCombat.stab(player);
    }
}
