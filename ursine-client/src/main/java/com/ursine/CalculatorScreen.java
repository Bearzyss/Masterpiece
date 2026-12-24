package com.ursine;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class CalculatorScreen extends ToolScreen {
    private TextFieldWidget input;
    private String s;
    private int at;

    public CalculatorScreen(Screen parent) { super("Calculator  ( + - * / and brackets )", parent); }

    @Override
    protected void init() {
        input = new TextFieldWidget(textRenderer, width / 2 - 100, height / 2 - 20, 200, 20, Text.literal("Sum"));
        input.setMaxLength(64);
        addDrawableChild(input);
        setInitialFocus(input);
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        super.render(c, mouseX, mouseY, delta);
        String result;
        try {
            s = input.getText().replace(" ", "");
            at = 0;
            double value = sum();
            if (at != s.length() || !Double.isFinite(value)) throw new NumberFormatException();
            result = "= " + java.math.BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
        } catch (RuntimeException e) {
            result = "= ...";
        }
        c.drawCenteredTextWithShadow(textRenderer, result, width / 2, height / 2 + 10, 0xFFFFFFFF);
    }

    private boolean eat(char ch) {
        if (at < s.length() && s.charAt(at) == ch) {
            at++;
            return true;
        }
        return false;
    }

    private double sum() {
        double v = product();
        while (true) {
            if (eat('+')) v += product();
            else if (eat('-')) v -= product();
            else return v;
        }
    }

    private double product() {
        double v = number();
        while (true) {
            if (eat('*')) v *= number();
            else if (eat('/')) v /= number();
            else return v;
        }
    }

    private double number() {
        if (eat('-')) return -number();
        if (eat('(')) {
            double v = sum();
            eat(')');
            return v;
        }
        int start = at;
        while (at < s.length() && "0123456789.".indexOf(s.charAt(at)) >= 0) at++;
        return Double.parseDouble(s.substring(start, at));
    }
}
