package ihh.neotpa;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public abstract sealed class TPARequest permits TPARequest.Normal, TPARequest.Here {
    private final ServerPlayer sender;
    private final ServerPlayer receiver;
    private final long timestamp;
    private static final long EXPIRATION_TIME = 60000; // 60 segundos en milisegundos

    public TPARequest(ServerPlayer sender, ServerPlayer receiver) {
        this.sender = sender;
        this.receiver = receiver;
        this.timestamp = System.currentTimeMillis();
    }

    public ServerPlayer getSender() {
        return sender;
    }

    public ServerPlayer getReceiver() {
        return receiver;
    }
    
    public boolean isExpired() {
        return System.currentTimeMillis() - timestamp > EXPIRATION_TIME;
    }
    
    public int getRemainingSeconds() {
        long remaining = EXPIRATION_TIME - (System.currentTimeMillis() - timestamp);
        return Math.max(0, (int)(remaining / 1000));
    }

    public abstract void execute();
    
    protected void teleportToDimension(ServerPlayer playerToTeleport, ServerPlayer targetPlayer) {
        ServerLevel targetLevel = targetPlayer.serverLevel();
        
        // Si están en diferentes dimensiones, necesitamos cambiar de dimensión
        if (playerToTeleport.level() != targetLevel) {
            // En versiones más recientes de NeoForge, simplemente usamos teleportTo con el nivel destino
            playerToTeleport.teleportTo(
                targetLevel,
                targetPlayer.getX(), 
                targetPlayer.getY(), 
                targetPlayer.getZ(),
                playerToTeleport.getYRot(),
                playerToTeleport.getXRot()
            );
        } else {
            // Si están en la misma dimensión, teletransporte simple
            playerToTeleport.teleportTo(
                targetPlayer.getX(), 
                targetPlayer.getY(), 
                targetPlayer.getZ()
            );
        }
    }

    public static final class Normal extends TPARequest {
        public Normal(ServerPlayer sender, ServerPlayer receiver) {
            super(sender, receiver);
        }

        @Override
        public void execute() {
            teleportToDimension(getSender(), getReceiver());
        }
    }

    public static final class Here extends TPARequest {
        public Here(ServerPlayer sender, ServerPlayer receiver) {
            super(sender, receiver);
        }

        @Override
        public void execute() {
            teleportToDimension(getReceiver(), getSender());
        }
    }
}
