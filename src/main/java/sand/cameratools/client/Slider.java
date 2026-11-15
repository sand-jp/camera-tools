package sand.cameratools.client;

import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;
import java.util.function.DoubleSupplier;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/** A slider in steps, between two numbers. */
final class Slider extends AbstractSliderButton {
	private final double min;
	private final double max;
	private final double step;
	private final DoubleConsumer set;
	private final DoubleFunction<Component> text;

	Slider(int x, int y, int width, double min, double max, double step, DoubleSupplier get, DoubleConsumer set, DoubleFunction<Component> text) {
		super(x, y, width, 20, text.apply(get.getAsDouble()), Mth.clamp((get.getAsDouble() - min) / (max - min), 0.0, 1.0));
		this.min = min;
		this.max = max;
		this.step = step;
		this.set = set;
		this.text = text;
	}

	private double current() {
		return Mth.clamp(min + Math.round(value * (max - min) / step) * step, min, max);
	}

	@Override
	protected void updateMessage() {
		setMessage(text.apply(current()));
	}

	@Override
	protected void applyValue() {
		set.accept(current());
	}
}
