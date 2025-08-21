package ihh.neotpa;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedList;
import java.util.Iterator;

public class TPAManager {
    public static final String TPA_SENT_0 = "commands.neotpa.tpa.sent.0";
    public static final String TPA_SENT_1 = "commands.neotpa.tpa.sent.1";
    public static final String TPA_RECEIVED_0 = "commands.neotpa.tpa.received.0";
    public static final String TPA_RECEIVED_1 = "commands.neotpa.tpa.received.1";
    public static final String TPA_ALREADY_SENT = "commands.neotpa.tpa.already_sent";
    public static final String TPA_EXPIRED_SENDER = "commands.neotpa.tpa.expired.sender";
    public static final String TPA_EXPIRED_RECEIVER = "commands.neotpa.tpa.expired.receiver";
    public static final String TPAHERE_SENT_0 = "commands.neotpa.tpahere.sent.0";
    public static final String TPAHERE_SENT_1 = "commands.neotpa.tpahere.sent.1";
    public static final String TPAHERE_RECEIVED_0 = "commands.neotpa.tpahere.received.0";
    public static final String TPAHERE_RECEIVED_1 = "commands.neotpa.tpahere.received.1";
    public static final String TPAHERE_ALREADY_SENT = "commands.neotpa.tpahere.already_sent";
    public static final String TPAHERE_EXPIRED_SENDER = "commands.neotpa.tpahere.expired.sender";
    public static final String TPAHERE_EXPIRED_RECEIVER = "commands.neotpa.tpahere.expired.receiver";
    public static final String TPACCEPT_SUCCESS_FROM = "commands.neotpa.tpaccept.success_from";
    public static final String TPACCEPT_SUCCESS_TO = "commands.neotpa.tpaccept.success_to";
    public static final String TPACCEPT_TELEPORTING = "commands.neotpa.tpaccept.teleporting";
    public static final String TPACCEPT_FAILURE_DIMENSION = "commands.neotpa.tpaccept.failure_dimension";
    public static final String TPACCEPT_FAILURE_NO_TPA = "commands.neotpa.tpaccept.failure_no_tpa";
    public static final String TPACCEPT_FAILURE_NO_TPA_FROM_PLAYER = "commands.neotpa.tpaccept.failure_no_tpa_from_player";
    public static final String TPDENY_SUCCESS_FROM = "commands.neotpa.tpdeny.success_from";
    public static final String TPDENY_SUCCESS_TO = "commands.neotpa.tpdeny.success_to";
    public static final String TPDENY_FAILURE_NO_TPA = "commands.neotpa.tpdeny.failure_no_tpa";
    public static final String TPDENY_FAILURE_NO_TPA_FROM_PLAYER = "commands.neotpa.tpdeny.failure_no_tpa_from_player";
    public static final String TPCANCEL_SUCCESS_FROM = "commands.neotpa.tpcancel.success_from";
    public static final String TPCANCEL_SUCCESS_TO = "commands.neotpa.tpcancel.success_to";
    public static final String TPCANCEL_FAILURE_NO_TPA = "commands.neotpa.tpcancel.failure_no_tpa";
    public static final String TPCANCEL_FAILURE_NO_TPA_FROM_PLAYER = "commands.neotpa.tpcancel.failure_no_tpa_from_player";
    public static final String TELEPORT_SUCCESS = "commands.neotpa.teleport.success";
    public static final String TPLIST_HEADER = "commands.neotpa.tplist.header";
    public static final String TPLIST_INCOMING = "commands.neotpa.tplist.incoming";
    public static final String TPLIST_OUTGOING = "commands.neotpa.tplist.outgoing";
    public static final String TPLIST_EMPTY = "commands.neotpa.tplist.empty";
    private static final LinkedList<TPARequest> REQUESTS = new LinkedList<>();

    public static void tpa(ServerPlayer from, ServerPlayer to) {
        cleanExpiredRequests();
        TPARequest.Normal request = new TPARequest.Normal(from, to);
        if (!REQUESTS.contains(request)) {
            REQUESTS.addFirst(request);
            
            // Mensaje al emisor
            from.sendSystemMessage(translatableColored(TPA_SENT_0, ChatFormatting.GOLD, nameColored(to)));
            from.sendSystemMessage(translatableColored(TPA_SENT_1, ChatFormatting.GRAY, 
                clickableCommand("/tpcancel", ChatFormatting.RED, "Cancelar solicitud")));
            
            // Mensaje al receptor con botones clicables
            to.sendSystemMessage(Component.literal("\n").append(
                translatableColored(TPA_RECEIVED_0, ChatFormatting.AQUA, nameColored(from))));
            
            MutableComponent acceptButton = clickableCommand("/tpaccept", ChatFormatting.GREEN, "Clic para aceptar");
            MutableComponent denyButton = clickableCommand("/tpdeny", ChatFormatting.RED, "Clic para rechazar");
            
            to.sendSystemMessage(translatableColored(TPA_RECEIVED_1, ChatFormatting.GRAY, acceptButton, denyButton));
            
            // Sonido de notificación
            to.playNotifySound(SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.5f, 1.0f);
            
        } else {
            from.sendSystemMessage(translatableColored(TPA_ALREADY_SENT, ChatFormatting.RED, nameColored(to)));
        }
    }

    public static void tpaHere(ServerPlayer from, ServerPlayer to) {
        cleanExpiredRequests();
        TPARequest.Here request = new TPARequest.Here(from, to);
        if (!REQUESTS.contains(request)) {
            REQUESTS.addFirst(request);
            
            // Mensaje al emisor
            from.sendSystemMessage(translatableColored(TPAHERE_SENT_0, ChatFormatting.GOLD, nameColored(to)));
            from.sendSystemMessage(translatableColored(TPAHERE_SENT_1, ChatFormatting.GRAY,
                clickableCommand("/tpcancel", ChatFormatting.RED, "Cancelar solicitud")));
            
            // Mensaje al receptor con botones clicables
            to.sendSystemMessage(Component.literal("\n").append(
                translatableColored(TPAHERE_RECEIVED_0, ChatFormatting.LIGHT_PURPLE, nameColored(from))));
            
            MutableComponent acceptButton = clickableCommand("/tpaccept", ChatFormatting.GREEN, "Clic para aceptar");
            MutableComponent denyButton = clickableCommand("/tpdeny", ChatFormatting.RED, "Clic para rechazar");
            
            to.sendSystemMessage(translatableColored(TPAHERE_RECEIVED_1, ChatFormatting.GRAY, acceptButton, denyButton));
            
            // Sonido de notificación
            to.playNotifySound(SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.5f, 1.0f);
            
        } else {
            from.sendSystemMessage(translatableColored(TPAHERE_ALREADY_SENT, ChatFormatting.RED, nameColored(to)));
        }
    }

    public static void tpAccept(ServerPlayer to, @Nullable ServerPlayer from) {
        cleanExpiredRequests();
        TPARequest request = getRequest(from, to);
        if (request != null) {
            if (request.isExpired()) {
                to.sendSystemMessage(translatableColored(TPACCEPT_FAILURE_NO_TPA, ChatFormatting.RED));
                REQUESTS.remove(request);
                return;
            }
            
            // Ya no verificamos si est\u00e1n en la misma dimensi\u00f3n, ahora lo manejamos
            // Notificar teletransporte inminente
            request.getSender().sendSystemMessage(translatableColored(TPACCEPT_SUCCESS_FROM, ChatFormatting.GREEN, nameColored(request.getReceiver())));
            request.getReceiver().sendSystemMessage(translatableColored(TPACCEPT_SUCCESS_TO, ChatFormatting.GREEN, nameColored(request.getSender())));
            
            // Si est\u00e1n en diferentes dimensiones, avisar
            if (request.getSender().level() != request.getReceiver().level()) {
                ServerPlayer teleportingPlayer = (request instanceof TPARequest.Normal) ? request.getSender() : request.getReceiver();
                ServerPlayer targetPlayer = (request instanceof TPARequest.Normal) ? request.getReceiver() : request.getSender();
                
                String dimensionName = getDimensionName(targetPlayer.level());
                teleportingPlayer.sendSystemMessage(Component.literal("\u00a7d⚡ Viajando a " + dimensionName + "..."));
            }
            
            // Efectos de sonido
            request.getSender().playNotifySound(SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.7f, 1.0f);
            request.getReceiver().playNotifySound(SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.7f, 1.0f);
            
            // Ejecutar teletransporte con un peque\u00f1o delay
            request.getSender().sendSystemMessage(translatableColored(TPACCEPT_TELEPORTING, ChatFormatting.LIGHT_PURPLE, Component.literal("3")));
            
            request.execute();
            REQUESTS.remove(request);
            
            // Mensaje de \u00e9xito
            request.getSender().sendSystemMessage(translatableColored(TELEPORT_SUCCESS, ChatFormatting.GREEN));
        } else if (from != null) {
            to.sendSystemMessage(translatableColored(TPACCEPT_FAILURE_NO_TPA_FROM_PLAYER, ChatFormatting.RED, nameColored(from)));
        } else {
            to.sendSystemMessage(translatableColored(TPACCEPT_FAILURE_NO_TPA, ChatFormatting.RED));
        }
    }

    public static void tpDeny(ServerPlayer to, @Nullable ServerPlayer from) {
        cleanExpiredRequests();
        TPARequest request = getRequest(from, to);
        if (request != null) {
            REQUESTS.remove(request);
            request.getSender().sendSystemMessage(translatableColored(TPDENY_SUCCESS_FROM, ChatFormatting.RED, nameColored(request.getReceiver())));
            request.getReceiver().sendSystemMessage(translatableColored(TPDENY_SUCCESS_TO, ChatFormatting.YELLOW, nameColored(request.getSender())));
            
            // Sonido de rechazo
            request.getSender().playNotifySound(SoundEvents.VILLAGER_NO, SoundSource.PLAYERS, 0.5f, 1.0f);
            
        } else if (from != null) {
            to.sendSystemMessage(translatableColored(TPDENY_FAILURE_NO_TPA_FROM_PLAYER, ChatFormatting.RED, nameColored(from)));
        } else {
            to.sendSystemMessage(translatableColored(TPDENY_FAILURE_NO_TPA, ChatFormatting.RED));
        }
    }

    public static void tpCancel(ServerPlayer from, @Nullable ServerPlayer to) {
        cleanExpiredRequests();
        TPARequest request = getRequest(from, to);
        if (request != null) {
            REQUESTS.remove(request);
            request.getSender().sendSystemMessage(translatableColored(TPCANCEL_SUCCESS_FROM, ChatFormatting.YELLOW, nameColored(request.getReceiver())));
            request.getReceiver().sendSystemMessage(translatableColored(TPCANCEL_SUCCESS_TO, ChatFormatting.GRAY, nameColored(request.getSender())));
        } else if (to != null) {
            from.sendSystemMessage(translatableColored(TPCANCEL_FAILURE_NO_TPA_FROM_PLAYER, ChatFormatting.RED, nameColored(to)));
        } else {
            from.sendSystemMessage(translatableColored(TPCANCEL_FAILURE_NO_TPA, ChatFormatting.RED));
        }
    }

    @Nullable
    private static TPARequest getRequest(@Nullable ServerPlayer from, @Nullable ServerPlayer to) {
        for (TPARequest e : REQUESTS) {
            if ((from == null || e.getSender().equals(from)) && (to == null || e.getReceiver().equals(to))) {
                return e;
            }
        }
        return null;
    }

    private static MutableComponent literalColored(String text, ChatFormatting color) {
        return Component.literal(text).withStyle(color);
    }

    private static MutableComponent translatableColored(String text, ChatFormatting color, Object... args) {
        return Component.translatable(text, args).withStyle(color);
    }
    
    private static MutableComponent nameColored(Player player) {
        return literalColored(player.getGameProfile().getName(), ChatFormatting.AQUA)
            .withStyle(ChatFormatting.BOLD);
    }
    
    private static MutableComponent clickableCommand(String command, ChatFormatting color, String hoverText) {
        return literalColored(command, color)
            .withStyle(style -> style
                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, command))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal(hoverText)))
                .withUnderlined(true));
    }
    
    private static void cleanExpiredRequests() {
        Iterator<TPARequest> iterator = REQUESTS.iterator();
        while (iterator.hasNext()) {
            TPARequest request = iterator.next();
            if (request.isExpired()) {
                // Notificar expiración
                if (request instanceof TPARequest.Normal) {
                    request.getSender().sendSystemMessage(translatableColored(TPA_EXPIRED_SENDER, ChatFormatting.GRAY, nameColored(request.getReceiver())));
                    request.getReceiver().sendSystemMessage(translatableColored(TPA_EXPIRED_RECEIVER, ChatFormatting.GRAY, nameColored(request.getSender())));
                } else {
                    request.getSender().sendSystemMessage(translatableColored(TPAHERE_EXPIRED_SENDER, ChatFormatting.GRAY, nameColored(request.getReceiver())));
                    request.getReceiver().sendSystemMessage(translatableColored(TPAHERE_EXPIRED_RECEIVER, ChatFormatting.GRAY, nameColored(request.getSender())));
                }
                iterator.remove();
            }
        }
    }
    
    public static void tpList(ServerPlayer player) {
        cleanExpiredRequests();
        
        boolean hasRequests = false;
        MutableComponent header = translatableColored(TPLIST_HEADER, ChatFormatting.YELLOW);
        
        for (TPARequest request : REQUESTS) {
            if (request.getSender().equals(player) || request.getReceiver().equals(player)) {
                if (!hasRequests) {
                    player.sendSystemMessage(header);
                    hasRequests = true;
                }
                
                if (request.getReceiver().equals(player)) {
                    // Solicitud entrante
                    player.sendSystemMessage(translatableColored(TPLIST_INCOMING, ChatFormatting.AQUA,
                        nameColored(request.getSender()),
                        Component.literal(String.valueOf(request.getRemainingSeconds()))));
                } else {
                    // Solicitud saliente
                    player.sendSystemMessage(translatableColored(TPLIST_OUTGOING, ChatFormatting.GREEN,
                        nameColored(request.getReceiver()),
                        Component.literal(String.valueOf(request.getRemainingSeconds()))));
                }
            }
        }
        
        if (!hasRequests) {
            player.sendSystemMessage(translatableColored(TPLIST_EMPTY, ChatFormatting.GRAY));
        }
    }
    
    private static String getDimensionName(Level level) {
        if (level.dimension() == Level.OVERWORLD) {
            return "Overworld";
        } else if (level.dimension() == Level.NETHER) {
            return "Nether";
        } else if (level.dimension() == Level.END) {
            return "End";
        } else {
            return level.dimension().location().toString();
        }
    }
}
