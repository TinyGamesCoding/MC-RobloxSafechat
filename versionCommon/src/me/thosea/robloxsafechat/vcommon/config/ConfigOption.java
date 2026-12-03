package me.thosea.robloxsafechat.vcommon.config;

import com.google.gson.JsonElement;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.util.function.BiConsumer;

public class ConfigOption<T> {
	public static final OptionType<Boolean> BOOLEAN_TYPE = new OptionType<>() {
		@Override
		public void write(JsonWriter writer, Boolean value) throws IOException {
			writer.value(value.booleanValue());
		}
		@Override
		public Boolean deserialize(JsonElement element) {
			return element.getAsBoolean();
		}
		@Override
		public Boolean nextValue(Boolean value) {
			return !value;
		}
	};
	public static final OptionType<String> STRING_TYPE = new OptionType<>() {
		@Override
		public void write(JsonWriter writer, String value) throws IOException {
			writer.value(value);
		}
		@Override
		public String deserialize(JsonElement element) {
			return element.getAsString();
		}
		@Override
		public String nextValue(String value) {
			throw new UnsupportedOperationException(); // ConfigOption uses buttons for this
		}
	};

	public static OptionType<Float> floatOptionType(float min, float max) {
		return new OptionType<>() {
			@Override
			public void write(JsonWriter writer, Float value) throws IOException {
				writer.value(value.floatValue());
			}
			@Override
			public Float deserialize(JsonElement element) {
				return element.getAsFloat();
			}
			@Override
			public Float nextValue(Float value) {
				value += 0.1f;
				if(value > max || value < min) {
					return min;
				} else {
					return Math.round(value * 10) / 10.0f; // round to nearest 0.1
				}
			}
		};
	}

	private final String id;
	private T value;
	private final T defaultValue;
	private final OptionType<T> type;

	private final BiConsumer<T, ConfigButtonSetter> updater;

	public ConfigOption(
			String id,
			OptionType<T> type,
			T defaultValue,
			BiConsumer<T, ConfigButtonSetter> updater
	) {
		this.id = id;
		this.type = type;
		this.defaultValue = defaultValue;
		this.value = defaultValue;
		this.updater = updater;
	}

	public String getId() {return id;}
	public T get() {return value;}
	public T getDefault() {return defaultValue;}
	public OptionType<T> getType() {return type;}
	public BiConsumer<T, ConfigButtonSetter> getUpdater() {return updater;}

	public void load(T value) {
		this.value = value;
	}
	public void loadDefault() {
		this.value = defaultValue;
	}
	public void loadFrom(JsonElement primitive) {
		load(this.type.deserialize(primitive));
	}

	public void write(JsonWriter writer) throws IOException {
		this.type.write(writer, this.value);
	}

	public interface OptionType<T> {
		void write(JsonWriter writer, T value) throws IOException;
		T deserialize(JsonElement element);
		T nextValue(T current);
	}
}