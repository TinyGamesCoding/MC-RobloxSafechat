package me.thosea.robloxsafechat.vcommon.config;

import java.util.List;

public final class SafechatConfig {
	private SafechatConfig() {}

	public static final SafechatConfig INSTANCE = new SafechatConfig();

	public final ConfigOption<String> selectedPreset = new ConfigOption<>(
			"selected_preset",
			ConfigOption.STRING_TYPE,
			"Roblox",
			(value, updater) -> {
				updater.setText("config_preset", value);
			}
	);

	public final ConfigOption<Float> scale = new ConfigOption<>(
			"scale",
			ConfigOption.floatOptionType(0.4f, 1.2f),
			0.8f,
			(value, updater) -> {
				updater.setText("config_scale", value);
			}
	);
	public final ConfigOption<Boolean> instantlySend = new ConfigOption<>(
			"instantly_send",
			ConfigOption.BOOLEAN_TYPE,
			true,
			(value, setter) -> {
				setter.setTextTooltip(
						value ? "config_instantly_send_on" : "config_instantly_send_off",
						value ? "config_instantly_send_tooltip_on" : "config_instantly_send_tooltip_off"
				);
			}
	);
	public final ConfigOption<Boolean> closeAfterSend = new ConfigOption<>(
			"close_after_send",
			ConfigOption.BOOLEAN_TYPE,
			true,
			(value, setter) -> {
				setter.setTextTooltip(
						value ? "config_close_after_send_on" : "config_close_after_send_off",
						value ? "config_close_after_send_tooltip_on" : "config_close_after_send_tooltip_off"
				);
			}
	);
	public final ConfigOption<Float> textScaleThreshold = new ConfigOption<>(
			"text_scale_threshold",
			ConfigOption.floatOptionType(0.4f, 1f),
			0.7f,
			(value, setter) -> {
				setter.setText("config_text_scale_threshold", value);
				setter.setTooltip("config_text_scale_threshold_tooltip");
			}
	);

	public final ConfigOption<Boolean> groupsAreAlsoTexts = new ConfigOption<>(
			"groups_are_also_texts",
			ConfigOption.BOOLEAN_TYPE,
			false,
			(value, setter) -> {
				setter.setTextTooltip(
						value ? "config_groups_are_also_texts_on" : "config_groups_are_also_texts_off",
						value ? "config_groups_are_also_texts_tooltip_on" : "config_groups_are_also_texts_tooltip_off"
				);
			}
	);
	public final ConfigOption<Boolean> showArrowsNextToGroups = new ConfigOption<>(
			"show_arrows_next_to_groups",
			ConfigOption.BOOLEAN_TYPE,
			true,
			(value, setter) -> {
				setter.setTextTooltip(
						value ? "config_show_arrows_next_to_groups_on" : "config_show_arrows_next_to_groups_off",
						value ? "config_show_arrows_next_to_groups_tooltip_on" : "config_show_arrows_next_to_groups_tooltip_off"
				);
			}
	);
	public final ConfigOption<Boolean> flipGroups = new ConfigOption<>(
			"flip_groups",
			ConfigOption.BOOLEAN_TYPE,
			true,
			(value, setter) -> {
				setter.setTextTooltip(
						value ? "config_flip_groups_on" : "config_flip_groups_off",
						value ? "config_flip_groups_tooltip_on" : "config_flip_groups_tooltip_off"
				);
			}
	);

	public final ConfigOption<Float> opacityMultiplier = new ConfigOption<>(
			"opacity_multiplier",
			ConfigOption.floatOptionType(0f, 1.5f),
			1.0f,
			(value, setter) -> {
				setter.setText("config_opacity_multiplier", value);
				setter.setTooltip("config_opacity_multiplier_tooltip");
			}
	);
	public final ConfigOption<Boolean> chatFieldFillAffectsOpacity = new ConfigOption<>(
			"chat_field_fill_affects_opacity",
			ConfigOption.BOOLEAN_TYPE,
			true,
			(value, setter) -> {
				setter.setTextTooltip(
						value ? "config_chat_field_fill_affects_opacity_on" : "config_chat_field_fill_affects_opacity_off",
						value ? "config_chat_field_fill_affects_opacity_tooltip_on" : "config_chat_field_fill_affects_opacity_tooltip_off"
				);
			}
	);
	public final ConfigOption<Boolean> mouseAffectsOpacity = new ConfigOption<>(
			"mouse_affects_opacity",
			ConfigOption.BOOLEAN_TYPE,
			true,
			(value, setter) -> {
				setter.setTextTooltip(
						value ? "config_mouse_affects_opacity_on" : "config_mouse_affects_opacity_off",
						value ? "config_mouse_affects_opacity_tooltip_on" : "config_mouse_affects_opacity_tooltip_off"
				);
			}
	);

	public final List<ConfigOption<?>> allOptions = List.of(
			selectedPreset,
			scale,
			instantlySend,
			closeAfterSend,
			textScaleThreshold,
			groupsAreAlsoTexts,
			showArrowsNextToGroups,
			flipGroups,
			opacityMultiplier,
			chatFieldFillAffectsOpacity,
			mouseAffectsOpacity
	);
}