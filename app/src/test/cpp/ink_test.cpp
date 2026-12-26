#include "tone.hpp"
#include <cstdio>
int main(){
    constexpr int w=480,h=240;
    int ink=0,miss=0,falseInk=0;
    for(int delta:{9,13,17,25,45}){
        std::vector<uint8_t> p(w*h*4,255);
        for(int y=0;y<h;y++) for(int x=0;x<w;x++){
            int lum=162+x/7+(37*x+11*y)%5-(x%24==12?delta:0);
            for(int k=0;k<3;k++) p[(y*w+x)*4+k]=lum;
        }
        int a[]={3,0,0,0,0,100};
        if(!scan::process(p.data(),w,h,w*4,a)) return 2;
        for(int i=0;i<w*h;i++){
            if(i%24==12){ ink++; miss+=p[4*i]>0; }
            else falseInk+=p[4*i]==0;
        }
    }
    printf("ink=%d missed=%d false=%d\n",ink,miss,falseInk);
    return falseInk>0 || miss>ink/10;
}
