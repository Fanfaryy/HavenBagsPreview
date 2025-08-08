package me.github.arturoatomplay.havenbagspreview.tooltip;

import com.google.gson.Gson;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import me.github.arturoatomplay.havenbagspreview.BackpackContent;
import net.minecraft.world.item.component.CustomData;

import java.util.Optional;

public class TooltipManager {
    private static final Gson gson = new Gson();

    public static Optional<TooltipComponent> getCustomTooltip(ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();

        if (!tag.contains("bag-uuid") || tag.getString("bag-uuid").orElse("").equals("null")) return Optional.empty();
        if (!tag.contains("bag-preview-content")) return Optional.empty();
        if (!tag.contains("bag-size")) return Optional.empty();

        int bagSlots = tag.getInt("bag-size").orElse(0);
        if (bagSlots <= 0) return Optional.empty();
        NonNullList<ItemStack> bagInventory = NonNullList.withSize(bagSlots, ItemStack.EMPTY);

        String contentJson = tag.getString("bag-preview-content").orElse("");
        if (contentJson.isEmpty()) return Optional.empty();
        BackpackContent backpackContent = gson.fromJson(contentJson, BackpackContent.class);

        for (BackpackContent.ItemData item : backpackContent.items) {
            int slot = item.getSlot();

            if (slot < bagInventory.size()) {
                bagInventory.set(slot, item.getItemStack());
            }
        }

        return Optional.of(new BackpackTooltip(bagInventory));
    }
}
