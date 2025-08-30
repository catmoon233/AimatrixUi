
package net.exmo.aimatrix_ui.content.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.item.ItemParser;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;


@Mod.EventBusSubscriber
public class ModCommands {
//	@SubscribeEvent
//	public static void registerCommand(RegisterCommandsEvent event) {
//		event.getDispatcher().register(Commands.literal("changeSlot").requires(s -> s.hasPermission(2)).then(Commands.argument("slot", IntegerArgumentType.integer(0, 8)).then(Commands.argument("name", EntityArgument.player()).executes(arguments -> {
//			((ServerPlayer) EntityArgument.getPlayer(arguments, "name")) = IntegerArgumentType.getInteger(arguments, "slot");
//			return 0;
//		}))));
//
//	}
}
