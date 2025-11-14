#ifndef EDGEDETECTION_GL_RENDERER_H
#define EDGEDETECTION_GL_RENDERER_H

#include <GLES2/gl2.h>
#include <opencv2/opencv.hpp>

class GLRenderer {
public:
    GLRenderer();
    ~GLRenderer();
    
    // Initialize OpenGL resources
    int initialize();
    
    // Update texture with processed frame
    int updateTexture(const cv::Mat& frame, GLuint textureId);
    
    // Render the texture to screen
    void render(int width, int height);
    
    // Cleanup resources
    void cleanup();
    
private:
    GLuint compileShader(GLenum type, const char* source);
    
    GLuint mProgram;
    GLuint mTextureId;
    GLint mPositionLoc;
    GLint mTexCoordLoc;
    GLint mTextureLoc;
    bool mInitialized;
};

#endif //EDGEDETECTION_GL_RENDERER_H

