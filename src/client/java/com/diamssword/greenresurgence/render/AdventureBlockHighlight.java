package com.diamssword.greenresurgence.render;

import com.diamssword.greenresurgence.MBlocks;
import com.diamssword.greenresurgence.blocks.DeployableLadderBlock;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.level.block.Block;

public class AdventureBlockHighlight {

    public static Map<Block,BlockHighlightContext> blocks = new HashMap<>();
    static {
        blocks.put(MBlocks.DEPLOYABLE_LADDER,(a,b,c)-> a.getValue(DeployableLadderBlock.MASTER));
    }



}
