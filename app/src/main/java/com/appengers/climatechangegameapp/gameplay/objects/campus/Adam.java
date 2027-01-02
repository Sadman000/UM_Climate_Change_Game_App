package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;
import com.appengers.climatechangegameapp.SpriteManager;

public class Adam extends CampusNPC {
    public Adam(Direction direction, float x, float y) {
        super("adam", direction, x, y);
    }

    @Override
    public void init() {
        super.init();
        spriteHandler.addSprite("slip", SpriteManager.getSprite("images/sprites/npc/adam/adam_slip.png"));
    }

    public void setSlipped(boolean slipped) {
        if (slipped) spriteHandler.setCurrentSprite("slip");
        else setDirection(getDirection());
    }

}
