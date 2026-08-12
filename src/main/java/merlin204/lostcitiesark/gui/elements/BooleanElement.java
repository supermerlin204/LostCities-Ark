package merlin204.lostcitiesark.gui.elements;

import merlin204.lostcitiesark.config.Configuration;
import merlin204.lostcitiesark.gui.GuiLCConfig;
import merlin204.lostcitiesark.varia.ComponentFactory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public class BooleanElement extends GuiElement {

    private final GuiLCConfig gui;
    private Component label = null;
    private final ButtonExt field;
    private final String attribute;
    private boolean value;

    public BooleanElement(GuiLCConfig gui, String page, int x, int y, String attribute) {
        super(page, x, y);
        this.gui = gui;
        this.attribute = attribute;
        Boolean c = gui.getLocalSetup().get().map(h -> (Boolean) h.toConfiguration().get(attribute)).orElse(false);
        value = c;
        field = new ButtonExt(x, y, 60, 16, getValueComponent(), button -> {
            value = !value;
            button.setMessage(getValueComponent());
            gui.getLocalSetup().get().ifPresent(profile -> {
                Configuration configuration = profile.toConfiguration();
                configuration.set(attribute, value);
                profile.copyFromConfiguration(configuration);
                gui.refreshPreview();
            });
        }) {
            // @todo 1.19.3
//            @Override
//            public void renderToolTip(PoseStack stack, int x, int y) {
//                gui.getLocalSetup().get().ifPresent(h -> {
//                    gui.renderTooltip(stack, h.toConfiguration().getValue(attribute).getComment(), x, y);
//                });
//            }
        };
        gui.addWidget(field);
    }

    private Component getValueComponent() {
        return ComponentFactory.translatable(value ? "gui.lostcities_ark.option.on" : "gui.lostcities_ark.option.off");
    }

    public BooleanElement label(String translationKey) {
        this.label = ComponentFactory.translatable(translationKey);
        return this;
    }

    @Override
    public void render(GuiGraphics graphics) {
        if (label != null) {
            if (field.visible) {
                graphics.drawString(gui.getFont(), label, 10, y + 5, 0xffffffff);
            }
        }
    }

    @Override
    public void update() {
        gui.getLocalSetup().get().ifPresent(profile -> {
            Boolean result = profile.toConfiguration().get(attribute);
            value = result;
            field.setMessage(getValueComponent());
        });
    }

    @Override
    public void setEnabled(boolean b) {
        field.active = b;
    }

    @Override
    public void setBasedOnMode(String mode) {
        field.visible = page.equalsIgnoreCase(mode);
    }
}
