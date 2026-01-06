package archives.tater.partcore;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.player.Player;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static net.minecraft.commands.Commands.*;
import static net.minecraft.commands.arguments.EntityArgument.getPlayers;
import static net.minecraft.commands.arguments.EntityArgument.players;

@SuppressWarnings("UnstableApiUsage")
public class Partcore implements ModInitializer {
	public static final String MOD_ID = "partcore";

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final AttachmentType<Unit> HARDCORE = AttachmentRegistry.create(id("hardcore"), builder -> builder
            .persistent(Unit.CODEC)
            .syncWith(Unit.STREAM_CODEC, AttachmentSyncPredicate.targetOnly())
            .copyOnDeath()
    );

    public static boolean isHardcore(Player player) {
        return player.hasAttached(HARDCORE);
    }

	@Override
	public void onInitialize() {
		// This code runs as soon as Minecraft is in a mod-load-ready state.
		// However, some things (like resources) may still be uninitialized.
		// Proceed with mild caution.
        CommandRegistrationCallback.EVENT.register((dispatcher, context, selection) -> {
            dispatcher.register(literal("partcore")
                    .requires(hasPermission(LEVEL_GAMEMASTERS))
                    .then(literal("enable")
                            .then(argument("target", players()).executes(command -> {
                                var players = getPlayers(command, "target");
                                for (var player : players)
                                    player.setAttached(HARDCORE, Unit.INSTANCE);
                                return players.size();
                            }))
                            .executes(command -> {
                                command.getSource().getPlayerOrException().setAttached(HARDCORE, Unit.INSTANCE);
                                return 1;
                            })
                    )
                    .then(literal("disable")
                            .then(argument("target", players()).executes(command -> {
                                var players = getPlayers(command, "target");
                                for (var player : players)
                                    player.removeAttached(HARDCORE);
                                return players.size();
                            }))
                            .executes(command -> {
                                command.getSource().getPlayerOrException().removeAttached(HARDCORE);
                                return 1;
                            })
                    )
            );
        });
	}
}