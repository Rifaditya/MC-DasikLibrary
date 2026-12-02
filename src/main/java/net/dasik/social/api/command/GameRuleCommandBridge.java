// Copyright (C) 2026 Dasik (Rifaditya) | GNU GPLv3
package net.dasik.social.api.command;

import java.math.BigInteger;
import java.util.Collections;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;
import net.dasik.social.api.annotation.DasikApiStatus;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.gamerules.GameRule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Two-way reactive synchronizer bridging Brigadier commands, Minecraft GameRules,
 * and persistent JSON configurations with Freedom Over Anti-Crash saturated bounds.
 */
@DasikApiStatus.Public
public class GameRuleCommandBridge {
    private static final Logger LOGGER = LoggerFactory.getLogger(GameRuleCommandBridge.class);

    public enum Type {
        BOOLEAN,
        INTEGER,
        DOUBLE,
        STRING
    }

    public enum Status {
        SUCCESS,
        SATURATED_WARNING,
        ERROR_NOT_FOUND,
        ERROR_PARSE
    }

    public static class SetResult {
        public final Status status;
        public final Object value;
        public final String message;

        public SetResult(Status status, Object value, String message) {
            this.status = status;
            this.value = value;
            this.message = message;
        }

        public Status getStatus() {
            return status;
        }

        public Status status() {
            return status;
        }

        public Object getValue() {
            return value;
        }

        public Object value() {
            return value;
        }

        public String getMessage() {
            return message;
        }

        public String message() {
            return message;
        }

        public boolean isSuccess() {
            return status == Status.SUCCESS || status == Status.SATURATED_WARNING;
        }

        public boolean isWarning() {
            return status == Status.SATURATED_WARNING;
        }

        public boolean isError() {
            return status == Status.ERROR_NOT_FOUND || status == Status.ERROR_PARSE;
        }

        public static SetResult success(Object value) {
            return new SetResult(Status.SUCCESS, value, "Successfully set value to " + value);
        }

        public static SetResult saturatedWarning(Object value, String message) {
            return new SetResult(Status.SATURATED_WARNING, value, message);
        }

        public static SetResult errorNotFound(String key) {
            return new SetResult(Status.ERROR_NOT_FOUND, null, "Configuration key '" + key + "' not found.");
        }

        public static SetResult errorParse(String rawValue, String reason) {
            return new SetResult(Status.ERROR_PARSE, null, "Failed to parse '" + rawValue + "': " + reason);
        }
    }

    public static class RuleEntry {
        private final String key;
        private final Type type;
        private final GameRule<?> rule;
        private final Object defaultValue;
        private volatile Object currentValue;
        private final double min;
        private final double max;

        public RuleEntry(String key, Type type, GameRule<?> rule, Object defaultValue, double min, double max) {
            this.key = key;
            this.type = type;
            this.rule = rule;
            this.defaultValue = defaultValue;
            this.currentValue = defaultValue;
            this.min = min;
            this.max = max;
        }

        public String getKey() {
            return key;
        }

        public Type getType() {
            return type;
        }

        public GameRule<?> getRule() {
            return rule;
        }

        public Object getDefaultValue() {
            return defaultValue;
        }

        public Object getCurrentValue() {
            return currentValue;
        }

        public void setCurrentValue(Object currentValue) {
            this.currentValue = currentValue;
        }

        public double getMin() {
            return min;
        }

        public double getMax() {
            return max;
        }
    }

    private final Map<String, RuleEntry> rules = new ConcurrentHashMap<>();
    private final Object indexLock = new Object();
    private volatile Map<String, String> normalizedIndex = new ConcurrentHashMap<>();
    private final Map<String, String> explicitAliases = new ConcurrentHashMap<>();
    private volatile UnaryOperator<String> keyNormalizer;
    private volatile boolean strictBounds = false;
    private Consumer<MinecraftServer> saveCallback;

    public GameRuleCommandBridge() {
    }

    public GameRuleCommandBridge withStrictBounds(boolean strictBounds) {
        this.strictBounds = strictBounds;
        return this;
    }

    public GameRuleCommandBridge withKeyNormalizer(UnaryOperator<String> normalizer) {
        synchronized (indexLock) {
            this.keyNormalizer = normalizer;
            rebuildNormalizedIndex();
        }
        return this;
    }

    public GameRuleCommandBridge registerAlias(String alias, String canonicalKey) {
        if (alias != null && !alias.isBlank() && canonicalKey != null && !canonicalKey.isBlank()) {
            synchronized (indexLock) {
                String trimmedCanonical = canonicalKey.trim();
                String lowerAlias = alias.trim().toLowerCase(Locale.ROOT);
                explicitAliases.put(lowerAlias, trimmedCanonical);
                normalizedIndex.put(lowerAlias, trimmedCanonical);
                String customNormalized = normalizeRaw(alias);
                if (customNormalized != null && !customNormalized.isEmpty()) {
                    explicitAliases.put(customNormalized, trimmedCanonical);
                    normalizedIndex.put(customNormalized, trimmedCanonical);
                }
            }
        }
        return this;
    }

    public GameRuleCommandBridge registerBoolean(String key, boolean defaultValue) {
        return registerBoolean(key, null, defaultValue);
    }

    public GameRuleCommandBridge registerBoolean(String key, GameRule<Boolean> rule, boolean defaultValue) {
        Objects.requireNonNull(key, "key cannot be null");
        rules.put(key, new RuleEntry(key, Type.BOOLEAN, rule, defaultValue, 0.0, 1.0));
        indexKey(key);
        return this;
    }

    public GameRuleCommandBridge registerInteger(String key, int defaultValue, int min, int max) {
        return registerInteger(key, null, defaultValue, min, max);
    }

    public GameRuleCommandBridge registerInteger(String key, GameRule<Integer> rule, int defaultValue, int min, int max) {
        Objects.requireNonNull(key, "key cannot be null");
        if (min > max) {
            throw new IllegalArgumentException("min (" + min + ") cannot exceed max (" + max + ") for key '" + key + "'");
        }
        rules.put(key, new RuleEntry(key, Type.INTEGER, rule, defaultValue, min, max));
        indexKey(key);
        return this;
    }

    public GameRuleCommandBridge registerDouble(String key, double defaultValue, double min, double max) {
        return registerDouble(key, null, defaultValue, min, max);
    }

    public GameRuleCommandBridge registerDouble(String key, GameRule<?> rule, double defaultValue, double min, double max) {
        Objects.requireNonNull(key, "key cannot be null");
        if (Double.isNaN(min) || Double.isNaN(max) || min > max) {
            throw new IllegalArgumentException("Invalid bounds [" + min + ", " + max + "] for key '" + key + "'");
        }
        rules.put(key, new RuleEntry(key, Type.DOUBLE, rule, defaultValue, min, max));
        indexKey(key);
        return this;
    }

    public GameRuleCommandBridge registerString(String key, String defaultValue) {
        return registerString(key, null, defaultValue);
    }

    public GameRuleCommandBridge registerString(String key, GameRule<?> rule, String defaultValue) {
        Objects.requireNonNull(key, "key cannot be null");
        rules.put(key, new RuleEntry(key, Type.STRING, rule, defaultValue, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
        indexKey(key);
        return this;
    }

    public RuleEntry getRuleEntry(String key) {
        return resolveRuleEntry(key);
    }

    private RuleEntry resolveRuleEntry(String key) {
        if (key == null) {
            return null;
        }
        RuleEntry exact = rules.get(key);
        if (exact != null) {
            return exact;
        }
        String trimmed = key.trim();
        exact = rules.get(trimmed);
        if (exact != null) {
            return exact;
        }
        Map<String, String> index = this.normalizedIndex;
        String lower = trimmed.toLowerCase(Locale.ROOT);
        String mapped = index.get(lower);
        if (mapped == null) {
            String normalized = normalizeRaw(trimmed);
            if (normalized != null) {
                mapped = index.get(normalized);
            }
        }
        return mapped != null ? rules.get(mapped) : null;
    }

    private void indexKey(String canonicalKey) {
        synchronized (indexLock) {
            indexKeyInto(this.normalizedIndex, canonicalKey);
        }
    }

    private void indexKeyInto(Map<String, String> target, String canonicalKey) {
        String trimmed = canonicalKey.trim();
        target.put(trimmed.toLowerCase(Locale.ROOT), canonicalKey);
        String normalized = normalizeRaw(trimmed);
        if (normalized != null && !normalized.isEmpty()) {
            target.put(normalized, canonicalKey);
        }
    }

    private void rebuildNormalizedIndex() {
        synchronized (indexLock) {
            Map<String, String> rebuilt = new ConcurrentHashMap<>();
            for (String canonicalKey : rules.keySet()) {
                indexKeyInto(rebuilt, canonicalKey);
            }
            for (Map.Entry<String, String> aliasEntry : explicitAliases.entrySet()) {
                rebuilt.put(aliasEntry.getKey(), aliasEntry.getValue());
                String normalizedAlias = normalizeRaw(aliasEntry.getKey());
                if (normalizedAlias != null && !normalizedAlias.isEmpty()) {
                    rebuilt.put(normalizedAlias, aliasEntry.getValue());
                }
            }
            this.normalizedIndex = rebuilt;
        }
    }

    private String normalizeRaw(String key) {
        if (key == null) {
            return null;
        }
        String trimmed = key.trim();
        UnaryOperator<String> normalizer = this.keyNormalizer;
        String processed = trimmed;
        if (normalizer != null) {
            String applied = normalizer.apply(trimmed);
            if (applied != null) {
                processed = applied.trim();
            }
        }
        return processed.toLowerCase(Locale.ROOT);
    }

    public Set<String> getRegisteredKeys() {
        return Collections.unmodifiableSet(new TreeSet<>(rules.keySet()));
    }

    public Object getValue(ServerLevel level, String key) {
        RuleEntry entry = resolveRuleEntry(key);
        if (entry == null) {
            return null;
        }
        if (level != null && entry.getRule() != null) {
            try {
                Object val = readGameRuleValue(level, entry.getRule());
                if (val != null) {
                    if (entry.getType() == Type.DOUBLE && val instanceof Number num) {
                        double d = num.doubleValue();
                        entry.setCurrentValue(d);
                        return d;
                    } else if (entry.getType() == Type.INTEGER && val instanceof Number num) {
                        int i = num.intValue();
                        entry.setCurrentValue(i);
                        return i;
                    } else if (entry.getType() == Type.BOOLEAN && val instanceof Boolean b) {
                        entry.setCurrentValue(b);
                        return b;
                    } else if (entry.getType() == Type.STRING) {
                        String s = String.valueOf(val);
                        entry.setCurrentValue(s);
                        return s;
                    }
                    entry.setCurrentValue(val);
                    return val;
                }
            } catch (Exception ignored) {
            }
        }
        return entry.getCurrentValue();
    }

    @SuppressWarnings("unchecked")
    private <T> T readGameRuleValue(ServerLevel level, GameRule<T> rule) {
        return level.getGameRules().get(rule);
    }

    public SetResult setValue(ServerLevel level, String key, String rawValue) {
        RuleEntry entry = resolveRuleEntry(key);
        if (entry == null) {
            return SetResult.errorNotFound(key);
        }
        if (rawValue == null) {
            return SetResult.errorParse("null", "Value cannot be null.");
        }

        switch (entry.getType()) {
            case BOOLEAN -> {
                String trimmed = rawValue.trim().toLowerCase(Locale.ROOT);
                boolean boolVal;
                if (trimmed.equals("true") || trimmed.equals("1") || trimmed.equals("yes") || trimmed.equals("on")
                        || trimmed.equals("enable") || trimmed.equals("enabled")) {
                    boolVal = true;
                } else if (trimmed.equals("false") || trimmed.equals("0") || trimmed.equals("no") || trimmed.equals("off")
                        || trimmed.equals("disable") || trimmed.equals("disabled")) {
                    boolVal = false;
                } else {
                    return SetResult.errorParse(rawValue, "Expected boolean ('true' or 'false').");
                }
                entry.setCurrentValue(boolVal);
                if (level != null && entry.getRule() != null) {
                    syncGameRule(level, entry.getRule(), boolVal);
                }
                executeSave(level != null ? level.getServer() : null);
                return SetResult.success(boolVal);
            }
            case INTEGER -> {
                String trimmed = rawValue.trim();
                BigInteger parsedBig;
                try {
                    parsedBig = new BigInteger(trimmed);
                } catch (NumberFormatException e) {
                    return SetResult.errorParse(rawValue, "Not a valid integer.");
                }

                int min = (int) entry.getMin();
                int max = (int) entry.getMax();
                BigInteger bigMin = BigInteger.valueOf(min);
                BigInteger bigMax = BigInteger.valueOf(max);

                if (parsedBig.compareTo(bigMax) > 0) {
                    if (this.strictBounds) {
                        return SetResult.errorParse(rawValue,
                                "Value " + rawValue + " exceeds maximum bound (" + max + "). Allowed range is [" + min + ", " + max + "].");
                    }
                    entry.setCurrentValue(max);
                    if (level != null && entry.getRule() != null) {
                        syncGameRule(level, entry.getRule(), max);
                    }
                    executeSave(level != null ? level.getServer() : null);
                    return SetResult.saturatedWarning(max,
                            "Value " + rawValue + " exceeds maximum bound (" + max + "). Saturated to " + max + ".");
                } else if (parsedBig.compareTo(bigMin) < 0) {
                    if (this.strictBounds) {
                        return SetResult.errorParse(rawValue,
                                "Value " + rawValue + " is below minimum bound (" + min + "). Allowed range is [" + min + ", " + max + "].");
                    }
                    entry.setCurrentValue(min);
                    if (level != null && entry.getRule() != null) {
                        syncGameRule(level, entry.getRule(), min);
                    }
                    executeSave(level != null ? level.getServer() : null);
                    return SetResult.saturatedWarning(min,
                            "Value " + rawValue + " is below minimum bound (" + min + "). Saturated to " + min + ".");
                } else {
                    int val = parsedBig.intValue();
                    entry.setCurrentValue(val);
                    if (level != null && entry.getRule() != null) {
                        syncGameRule(level, entry.getRule(), val);
                    }
                    executeSave(level != null ? level.getServer() : null);
                    return SetResult.success(val);
                }
            }
            case DOUBLE -> {
                String trimmed = rawValue.trim();
                double parsed;
                try {
                    parsed = Double.parseDouble(trimmed);
                } catch (NumberFormatException e) {
                    return SetResult.errorParse(rawValue, "Not a valid decimal number.");
                }

                if (Double.isNaN(parsed) || Double.isInfinite(parsed)) {
                    return SetResult.errorParse(rawValue, "Value must be a finite number.");
                }

                double min = entry.getMin();
                double max = entry.getMax();

                if (parsed > max) {
                    if (this.strictBounds) {
                        return SetResult.errorParse(rawValue,
                                "Value " + rawValue + " exceeds maximum bound (" + max + "). Allowed range is [" + min + ", " + max + "].");
                    }
                    entry.setCurrentValue(max);
                    if (level != null && entry.getRule() != null) {
                        syncGameRule(level, entry.getRule(), max);
                    }
                    executeSave(level != null ? level.getServer() : null);
                    return SetResult.saturatedWarning(max,
                            "Value " + rawValue + " exceeds maximum bound (" + max + "). Saturated to " + max + ".");
                } else if (parsed < min) {
                    if (this.strictBounds) {
                        return SetResult.errorParse(rawValue,
                                "Value " + rawValue + " is below minimum bound (" + min + "). Allowed range is [" + min + ", " + max + "].");
                    }
                    entry.setCurrentValue(min);
                    if (level != null && entry.getRule() != null) {
                        syncGameRule(level, entry.getRule(), min);
                    }
                    executeSave(level != null ? level.getServer() : null);
                    return SetResult.saturatedWarning(min,
                            "Value " + rawValue + " is below minimum bound (" + min + "). Saturated to " + min + ".");
                } else {
                    entry.setCurrentValue(parsed);
                    if (level != null && entry.getRule() != null) {
                        syncGameRule(level, entry.getRule(), parsed);
                    }
                    executeSave(level != null ? level.getServer() : null);
                    return SetResult.success(parsed);
                }
            }
            case STRING -> {
                entry.setCurrentValue(rawValue);
                if (level != null && entry.getRule() != null) {
                    syncGameRule(level, entry.getRule(), rawValue);
                }
                executeSave(level != null ? level.getServer() : null);
                return SetResult.success(rawValue);
            }
        }
        return SetResult.errorParse(rawValue, "Unknown configuration type.");
    }

    public void resetToDefaults(ServerLevel level) {
        for (RuleEntry entry : rules.values()) {
            entry.setCurrentValue(entry.getDefaultValue());
            if (level != null && entry.getRule() != null) {
                syncGameRule(level, entry.getRule(), entry.getDefaultValue());
            }
        }
        executeSave(level != null ? level.getServer() : null);
    }

    public void setSaveCallback(Consumer<MinecraftServer> callback) {
        this.saveCallback = callback;
    }

    public void executeSave(MinecraftServer server) {
        if (this.saveCallback != null) {
            try {
                this.saveCallback.accept(server);
            } catch (Exception e) {
                LOGGER.error("GameRuleCommandBridge: Failed to execute save callback", e);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private <T> void syncGameRule(ServerLevel level, GameRule<T> rule, Object val) {
        try {
            if (rule != null && level != null) {
                Class<T> valClass = rule.valueClass();
                if (valClass.isInstance(val)) {
                    level.getGameRules().set(rule, valClass.cast(val), level.getServer());
                } else if (valClass == Integer.class && val instanceof Number num) {
                    level.getGameRules().set(rule, valClass.cast(num.intValue()), level.getServer());
                } else if (valClass == Boolean.class && val instanceof Boolean b) {
                    level.getGameRules().set(rule, valClass.cast(b), level.getServer());
                }
            }
        } catch (Exception e) {
            LOGGER.debug("GameRuleCommandBridge: Failed to sync GameRule '{}': {}", rule.id(), e.getMessage());
        }
    }
}
