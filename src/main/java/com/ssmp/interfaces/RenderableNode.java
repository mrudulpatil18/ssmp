package com.ssmp.interfaces;

import com.ssmp.renderer.RendererContext;

public interface RenderableNode extends TreeNode{
   void render(RendererContext ctx);
}
