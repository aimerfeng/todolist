package com.premiumtodo.ink.renderer

/**
 * OpenGL ES 3.0 着色器源代码
 * 
 * Requirements: 1.2, 1.3, 1.4
 */
object InkShaders {
    
    /**
     * 顶点着色器 - 处理笔触顶点位置和属性
     */
    const val STROKE_VERTEX_SHADER = """
        #version 300 es
        precision highp float;
        
        // 顶点属性
        layout(location = 0) in vec2 aPosition;
        layout(location = 1) in float aWidth;
        layout(location = 2) in float aPressure;
        layout(location = 3) in vec2 aNormal;
        
        // Uniforms
        uniform mat4 uMVPMatrix;
        uniform float uDryness;
        
        // 传递给片段着色器
        out float vPressure;
        out float vDryness;
        out vec2 vNormal;
        
        void main() {
            // 根据宽度和法线方向扩展顶点位置
            vec2 offset = aNormal * aWidth * 0.5;
            vec2 expandedPosition = aPosition + offset;
            
            gl_Position = uMVPMatrix * vec4(expandedPosition, 0.0, 1.0);
            vPressure = aPressure;
            vDryness = uDryness;
            vNormal = aNormal;
        }
    """

    /**
     * 片段着色器 - 处理墨水颜色和干燥效果
     * 
     * Requirements: 2.5, 2.6 - 湿墨水高光效果和干燥过渡
     */
    const val STROKE_FRAGMENT_SHADER = """
        #version 300 es
        precision highp float;
        
        // 从顶点着色器接收
        in float vPressure;
        in float vDryness;
        in vec2 vNormal;
        
        // Uniforms
        uniform vec4 uColor;
        uniform float uOpacity;
        
        // 输出颜色
        out vec4 fragColor;
        
        void main() {
            // 基础颜色
            vec4 baseColor = uColor;
            
            // 湿墨水效果 - 当 dryness 接近 0 时，添加高光
            float wetHighlight = (1.0 - vDryness) * 0.3;
            
            // 干燥后颜色加深效果
            float darkenFactor = 1.0 - (vDryness * 0.1);
            
            // 计算最终颜色
            vec3 finalColor = baseColor.rgb * darkenFactor;
            finalColor += vec3(wetHighlight); // 湿墨水高光
            
            // 边缘柔化 - 基于法线距离
            float edgeSoftness = 1.0 - abs(dot(vNormal, vNormal));
            float alpha = baseColor.a * uOpacity * (0.8 + 0.2 * edgeSoftness);
            
            // 压力影响透明度
            alpha *= (0.7 + 0.3 * vPressure);
            
            fragColor = vec4(finalColor, alpha);
        }
    """

    /**
     * 简单顶点着色器 - 用于背景渲染
     */
    const val SIMPLE_VERTEX_SHADER = """
        #version 300 es
        precision highp float;
        
        layout(location = 0) in vec2 aPosition;
        layout(location = 1) in vec2 aTexCoord;
        
        uniform mat4 uMVPMatrix;
        
        out vec2 vTexCoord;
        
        void main() {
            gl_Position = uMVPMatrix * vec4(aPosition, 0.0, 1.0);
            vTexCoord = aTexCoord;
        }
    """

    /**
     * 简单片段着色器 - 用于背景渲染
     */
    const val SIMPLE_FRAGMENT_SHADER = """
        #version 300 es
        precision highp float;
        
        in vec2 vTexCoord;
        
        uniform vec4 uColor;
        
        out vec4 fragColor;
        
        void main() {
            fragColor = uColor;
        }
    """
}
