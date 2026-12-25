#include "document.hpp"
#include <cstdio>
int main(){
    int fp=0, missed=0;
    for(int rim: {0,5,8,11}) for(int bg: {90,140,175}){
        std::vector<uint8_t> y(320*240,bg);
        for(int j=34-rim;j<206+rim;j++) for(int i=42-rim;i<278+rim;i++)
            y[j*320+i]=(j>=34 && j<206 && i>=42 && i<278)?222:16;
        bool hit=scan::detect(y.data(),320,240).confidence>=.70f;
        if(rim) fp+=hit;
        else missed+=!hit;
    }
    printf("frames accepted %d/9, plain missed %d/3\n",fp,missed);
    return fp+missed;
}
