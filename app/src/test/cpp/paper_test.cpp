#include "tone.hpp"
#include <chrono>
#include <cstdio>
#include <cassert>

// Synthetic shaded paper, thin grid, faint diagonal and blue ink.
int main() {
    constexpr int w=720,h=480;
    std::vector<uint8_t> original(w*h*4,255);
    for(int y=0;y<h;y++) for(int x=0;x<w;x++){
        int paper=142+x*107/w+(x*13+y*7)%7;
        int ink=(x%60==30||y%60==30)?42:(x==y?12:0);
        auto p=&original[4*(y*w+x)];
        p[0]=p[1]=p[2]=paper-ink;
        if(y>400 && x>350 && x<380) { p[0]=40; p[1]=61; p[2]=154; }
    }
    for(int mode=0;mode<8;mode++) {
        const int a[]={mode,0,0,0,0,100};
        auto out=original;
        auto start=std::chrono::steady_clock::now();
        if(!scan::process(out.data(),w,h,4*w,a)) return 1;
        double ms=std::chrono::duration<double,std::milli>(std::chrono::steady_clock::now()-start).count();
        double error=0,contrast=0;
        int clipped=0,paperCount=0,lines=0;
        for(int y=1;y<400;y++) for(int x=1;x<w-1;x++){
            int i=4*(w*y+x);
            if(y%60==30 || std::abs(y-x)<2) continue;
            if(x%60==30) {
                contrast+=(out[i-4]+out[i+4])*.5-out[i];
                lines++;
            } else {
                error+=std::abs(int(out[i])-245);
                clipped+=out[i]==255;
                paperCount++;
            }
        }
        printf("%d MAE %.2f clipped %d contrast %.2f ms %.2f\n",mode,error/paperCount,clipped,contrast/lines,ms);
        if(mode==0) assert(original==out);
        if(mode!=2 && mode!=3) assert(out[4*(w*420+360)+2]>out[4*(w*420+360)]);
        assert(contrast/lines>30);
    }
}
