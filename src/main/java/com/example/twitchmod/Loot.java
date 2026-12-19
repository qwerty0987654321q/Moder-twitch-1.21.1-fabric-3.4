package com.example.twitchmod;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Награды за уровни и товары магазина предметов. */
public final class Loot {
    public static final int MAX_LEVEL = 200;
    private static final int HAMMER_LEVEL = 100;
    private static final String[] REWARDS = {
            "Кожаный шлем модератора",
            "Кожаный нагрудник модератора",
            "Кожаные поножи модератора",
            "Кожаные ботинки модератора",
            "Палка порядка",
            "Золотой шлем модератора",
            "Золотой нагрудник модератора",
            "Золотые поножи модератора",
            "Золотые ботинки модератора",
            "Золотой меч модератора",
            "Кольчужный шлем модератора",
            "Кольчужный нагрудник модератора",
            "Кольчужные поножи модератора",
            "Кольчужные ботинки модератора",
            "Каменный меч модератора",
            "Железный шлем модератора",
            "Железный нагрудник модератора",
            "Железные поножи модератора",
            "Железные ботинки модератора",
            "Железный меч модератора",
            "Алмазный шлем модератора",
            "Алмазный нагрудник модератора",
            "Алмазные поножи модератора",
            "Алмазные ботинки модератора",
            "Алмазный меч модератора",
            "Незеритовый шлем модератора",
            "Незеритовый нагрудник модератора",
            "Незеритовые поножи модератора",
            "Незеритовые ботинки модератора",
            "Незеритовый меч модератора"};
    private static final int[] PRICES = {6, 4, 8, 5, 3, 10, 6, 4, 3, 5, 12, 8, 10, 4, 10, 15, 24, 40, 4, 4, 3, 5, 10, 9, 7, 8, 4, 7, 5, 6, 12, 18, 25, 35, 20, 48};

    public static String rewardName(int level) {
        if (level == HAMMER_LEVEL) return "Банхаммер";
        if (level <= REWARDS.length) return REWARDS[level - 1];
        int n = level - REWARDS.length - 1;
        return GEAR_NAMES[n % GEAR.length] + " «" + TIERS[n / GEAR.length] + "»";
    }

    private static final String[] TIERS = {"Бронза", "Серебро", "Золото", "Платина", "Легенда",
            "Изумруд", "Рубин", "Сапфир", "Обсидиан", "Незер", "Край", "Космос", "Бесконечность"};
    private static final String[] GEAR_NAMES = {"Меч смотрителя", "Кирка смотрителя", "Топор смотрителя",
            "Лопата смотрителя", "Мотыга смотрителя", "Лук смотрителя", "Арбалет смотрителя",
            "Трезубец смотрителя", "Булава смотрителя", "Шлем смотрителя", "Нагрудник смотрителя",
            "Поножи смотрителя", "Ботинки смотрителя", "Удочка смотрителя"};
    private static final Item[] GEAR = {Items.NETHERITE_SWORD, Items.NETHERITE_PICKAXE, Items.NETHERITE_AXE,
            Items.NETHERITE_SHOVEL, Items.NETHERITE_HOE, Items.BOW, Items.CROSSBOW, Items.TRIDENT, Items.MACE,
            Items.NETHERITE_HELMET, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_LEGGINGS,
            Items.NETHERITE_BOOTS, Items.FISHING_ROD};

    /** Уровни 31-100. Даже «Бронза» сильнее любой награды 1-30, дальше каждый ранг лучше. */
    private static ItemStack gear(ServerPlayerEntity p, int level) {
        int n = level - REWARDS.length - 1;
        int i = n % GEAR.length;
        int t = n / GEAR.length;
        ItemStack s = make(GEAR[i], 1);
        switch (i) {
            case 0 -> {
                enchant(p, s, Enchantments.SHARPNESS, 11 + t);
                enchant(p, s, Enchantments.LOOTING, 3 + t);
                enchant(p, s, Enchantments.FIRE_ASPECT, 2);
            }
            case 1, 3, 4 -> {
                enchant(p, s, Enchantments.EFFICIENCY, 7 + t);
                enchant(p, s, Enchantments.FORTUNE, 4 + t);
            }
            case 2 -> {
                enchant(p, s, Enchantments.SHARPNESS, 11 + t);
                enchant(p, s, Enchantments.EFFICIENCY, 7 + t);
            }
            case 5 -> {
                enchant(p, s, Enchantments.POWER, 6 + t);
                enchant(p, s, Enchantments.PUNCH, 2);
                enchant(p, s, Enchantments.FLAME, 1);
                enchant(p, s, Enchantments.INFINITY, 1);
            }
            case 6 -> {
                enchant(p, s, Enchantments.QUICK_CHARGE, 3);
                enchant(p, s, Enchantments.MULTISHOT, 1);
                enchant(p, s, Enchantments.PIERCING, 4 + t);
            }
            case 7 -> {
                enchant(p, s, Enchantments.IMPALING, 6 + t);
                enchant(p, s, Enchantments.LOYALTY, 3);
                enchant(p, s, Enchantments.CHANNELING, 1);
            }
            case 8 -> {
                enchant(p, s, Enchantments.DENSITY, 6 + t);
                enchant(p, s, Enchantments.BREACH, 4);
            }
            case 13 -> {
                enchant(p, s, Enchantments.LUCK_OF_THE_SEA, 4 + t);
                enchant(p, s, Enchantments.LURE, 3);
            }
            default -> {
                enchant(p, s, Enchantments.PROTECTION, 6 + t);
                if (i == 9) {
                    enchant(p, s, Enchantments.RESPIRATION, 3);
                    enchant(p, s, Enchantments.AQUA_AFFINITY, 1);
                }
                if (i == 10) enchant(p, s, Enchantments.THORNS, 3);
                if (i == 11) enchant(p, s, Enchantments.SWIFT_SNEAK, 3);
                if (i == 12) {
                    enchant(p, s, Enchantments.FEATHER_FALLING, 4 + t);
                    enchant(p, s, Enchantments.DEPTH_STRIDER, 3);
                }
            }
        }
        enchant(p, s, Enchantments.UNBREAKING, 3 + t);
        return enchant(p, s, Enchantments.MENDING, 1);
    }

    private static final Item[][] SETS = {
            {Items.LEATHER_HELMET, Items.LEATHER_CHESTPLATE, Items.LEATHER_LEGGINGS, Items.LEATHER_BOOTS, Items.STICK},
            {Items.GOLDEN_HELMET, Items.GOLDEN_CHESTPLATE, Items.GOLDEN_LEGGINGS, Items.GOLDEN_BOOTS, Items.GOLDEN_SWORD},
            {Items.CHAINMAIL_HELMET, Items.CHAINMAIL_CHESTPLATE, Items.CHAINMAIL_LEGGINGS, Items.CHAINMAIL_BOOTS, Items.STONE_SWORD},
            {Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS, Items.IRON_SWORD},
            {Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS, Items.DIAMOND_SWORD},
            {Items.NETHERITE_HELMET, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_LEGGINGS, Items.NETHERITE_BOOTS, Items.NETHERITE_SWORD}};
    private static final int[] PROT = {1, 2, 3, 3, 4, 5};

    /** Уровни 1-30: каждые 5 уровней новый материал (4 части брони и оружие), от кожи до незерита. */
    private static ItemStack starter(ServerPlayerEntity p, int level) {
        int m = (level - 1) / 5;
        int i = (level - 1) % 5;
        ItemStack s = make(SETS[m][i], 1);
        if (i < 4) {
            enchant(p, s, Enchantments.PROTECTION, PROT[m]);
            if (i == 3) enchant(p, s, Enchantments.FEATHER_FALLING, Math.min(4, m + 1));
        } else if (m == 0) {
            enchant(p, s, Enchantments.KNOCKBACK, 2);
        } else {
            enchant(p, s, Enchantments.SHARPNESS, m + 1);
        }
        enchant(p, s, Enchantments.UNBREAKING, 1 + m / 2);
        if (m >= 4) enchant(p, s, Enchantments.MENDING, 1);
        return s;
    }

    public static ItemStack reward(ServerPlayerEntity p, int level) {
        if (level == HAMMER_LEVEL) return named(make(TwitchMod.BAN_HAMMER, 1), "§5Банхаммер");
        ItemStack s = level <= REWARDS.length ? starter(p, level) : gear(p, level);
        return named(s, "§d" + rewardName(level));
    }

    public static int price(int item) {
        return PRICES[item];
    }

    private static final String[] MAT_PACKS = {"кожаная", "золотая", "кольчужная", "железная", "алмазная", "незеритовая"};
    private static final String[] MAT_ALIASES = {"leather", "golden", "chainmail", "iron", "diamond", "netherite"};
    private static final String[] TIER_ALIASES = {"bronze", "silver", "gold", "platinum", "legend", "emerald",
            "ruby", "sapphire", "obsidian", "nether", "end", "cosmos", "infinity"};

    /** Названия наборов для команды /twitchmod pack. */
    public static List<String> packNames() {
        List<String> names = new ArrayList<>();
        for (String t : TIERS) names.add(t.toLowerCase(Locale.ROOT));
        names.addAll(List.of(MAT_PACKS));
        names.add("старт");
        names.add("банхаммер");
        return names;
    }

    /** Набор по названию (рус. или англ.) либо null, если такого нет. */
    public static List<ItemStack> pack(ServerPlayerEntity p, String name) {
        String key = name.trim().toLowerCase(Locale.ROOT);
        List<ItemStack> items = new ArrayList<>();
        if (key.equals("старт") || key.equals("start")) {
            for (int l = 1; l <= 5; l++) items.add(reward(p, l));
            return items;
        }
        for (int m = 0; m < MAT_PACKS.length; m++) {
            if (key.equals(MAT_PACKS[m]) || key.equals(MAT_ALIASES[m])) {
                for (int l = m * 5 + 1; l <= m * 5 + 5; l++) items.add(reward(p, l));
                return items;
            }
        }
        if (key.equals("банхаммер") || key.equals("hammer") || key.equals("banhammer")) {
            items.add(named(make(TwitchMod.BAN_HAMMER, 1), "§5Банхаммер"));
            return items;
        }
        for (int t = 0; t < TIERS.length; t++) {
            if (!key.equals(TIERS[t].toLowerCase(Locale.ROOT)) && !key.equals(TIER_ALIASES[t])) continue;
            for (int i = 0; i < GEAR.length; i++) {
                int level = REWARDS.length + 1 + t * GEAR.length + i;
                items.add(named(gear(p, level), "§d" + GEAR_NAMES[i] + " «" + TIERS[t] + "»"));
            }
            return items;
        }
        return null;
    }

    public static ItemStack goods(int item) {
        return switch (item) {
            case 0 -> named(make(Items.GOLDEN_APPLE, 1), "§eЭнергетик стримера");
            case 1 -> named(make(Items.FIREWORK_ROCKET, 16), "§eХайп-ракеты x16");
            case 2 -> named(make(Items.ENDER_PEARL, 4), "§eЖемчуг Края x4");
            case 3 -> named(make(Items.NAME_TAG, 1), "§eБейдж (бирка)");
            case 4 -> named(make(Items.CAKE, 1), "§eТорт на донаты");
            case 5 -> named(make(Items.SPYGLASS, 1), "§eГлаз за чатом");
            case 6 -> named(make(Items.GOLDEN_CARROT, 16), "§eПерекус x16");
            case 7 -> named(make(Items.COOKED_BEEF, 16), "§eСтейки x16");
            case 8 -> named(make(Items.TORCH, 64), "§eФакелы x64");
            case 9 -> named(make(Items.ARROW, 64), "§eСтрелы x64");
            case 10 -> named(make(Items.EXPERIENCE_BOTTLE, 16), "§eПузырьки опыта x16");
            case 11 -> named(make(Items.OBSIDIAN, 16), "§eОбсидиан x16");
            case 12 -> named(make(Items.SADDLE, 1), "§eСедло");
            case 13 -> named(make(Items.LEAD, 3), "§eПоводки x3");
            case 14 -> named(make(Items.TNT, 8), "§eДинамит x8");
            case 15 -> named(make(Items.ENDER_CHEST, 1), "§eЭндер-сундук");
            case 16 -> named(make(Items.DIAMOND, 4), "§eАлмазы x4");
            case 17 -> named(make(Items.TOTEM_OF_UNDYING, 1), "§eТотем бессмертия");
            case 18 -> named(make(Items.BREAD, 32), "§eХлеб x32");
            case 19 -> named(make(Items.COOKED_CHICKEN, 16), "§eЖареная курица x16");
            case 20 -> named(make(Items.MILK_BUCKET, 1), "§eВедро молока");
            case 21 -> named(make(Items.OAK_LOG, 64), "§eДуб x64");
            case 22 -> named(make(Items.IRON_INGOT, 16), "§eЖелезо x16");
            case 23 -> named(make(Items.GOLD_INGOT, 8), "§eЗолото x8");
            case 24 -> named(make(Items.REDSTONE, 32), "§eРедстоун x32");
            case 25 -> named(make(Items.LAPIS_LAZULI, 32), "§eЛазурит x32");
            case 26 -> named(make(Items.BONE_MEAL, 32), "§eКостная мука x32");
            case 27 -> named(make(Items.SLIME_BALL, 8), "§eСлизь x8");
            case 28 -> named(make(Items.COMPASS, 1), "§eКомпас");
            case 29 -> named(make(Items.CLOCK, 1), "§eЧасы");
            case 30 -> named(make(Items.BREWING_STAND, 1), "§eВарочная стойка");
            case 31 -> named(make(Items.ANVIL, 1), "§eНаковальня");
            case 32 -> named(make(Items.ENCHANTING_TABLE, 1), "§eСтол зачарований");
            case 33 -> named(make(Items.SHULKER_BOX, 1), "§eШалкеровый ящик");
            case 34 -> named(make(Items.ENDER_EYE, 4), "§eОко Края x4");
            default -> named(make(Items.NETHERITE_INGOT, 1), "§eНезеритовый слиток");
        };
    }

    private static ItemStack make(Item item, int count) {
        return new ItemStack(item, count);
    }

    private static ItemStack named(ItemStack stack, String name) {
        stack.set(DataComponentTypes.CUSTOM_NAME, Text.literal(name));
        return stack;
    }

    private static ItemStack enchant(ServerPlayerEntity p, ItemStack stack, RegistryKey<Enchantment> key, int level) {
        stack.addEnchantment(p.getRegistryManager().get(RegistryKeys.ENCHANTMENT).entryOf(key), level);
        return stack;
    }
}
