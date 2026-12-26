#include "../../main/cpp/document.hpp"
#include <cassert>
#include <iostream>
int main() {
    const int w=192,h=160;
    for (int bg: {12,255}) for(int skew: {-14,0,15}) for(int shade: {0,1}) {
        std::vector<uint8_t> image(w*h,bg);
        for(int y=20;y<140;++y) for(int x=30;x<160;++x)
            image[y*w+x+skew*(y-20)/120]=205-shade*x/3;
        auto d=scan::detect(image.data(),w,h);
        assert(d.confidence>0.7f);
        assert(std::abs(d.corners[0]*w-30)<3);
        assert(std::abs(d.corners[4]*w-160-skew)<4);
    }
    std::vector<uint8_t> blank(w*h,240);
    assert(!scan::detect(blank.data(),w,h).confidence);
    for(int y=0;y<h;y++) for(int x=0;x<w;x++)
        if((x-90)*(x-90)+(y-80)*(y-80)<3600) blank[y*w+x]=25;
    assert(!scan::detect(blank.data(),w,h).confidence);
    assert(!scan::detect(nullptr,w,h).confidence);
    std::cout<<"15 checks passed\n";
}
