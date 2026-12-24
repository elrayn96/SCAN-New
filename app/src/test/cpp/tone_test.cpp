#include "tone.hpp"
#include <cassert>
#include <cstdio>
int main(){
    constexpr int w=211,h=137,s=4*w+8;
    std::vector<uint8_t> image(s*h,231);
    for(int y=0;y<h;y++) for(int x=0;x<w;x++){
        auto p=image.data()+y*s+x*4;
        p[0]=p[1]=p[2]=x==90?34:156+x/3;
        if(y==36) p[2]=250;
        p[3]=255;
    }
    for(int i=0;i<8;i++){
        int a[]={i,0,0,0,0,100};
        auto b=image;
        assert(scan::process(b.data(),w,h,s,a));
        assert((b==image)==(i==0));
        for(int y=0;y<h;y++){
            auto row=b.data()+y*s;
            assert(row[360]<row[356]);
            for(int x=0;x<w;x++){
                assert(row[4*x+3]==255);
                if(i==2 || i==3) assert(row[4*x]==row[4*x+1] && row[4*x]==row[4*x+2]);
                if(i==3) assert(row[4*x]==0 || row[4*x]==255);
            }
            for(int j=w*4;j<s;j++) assert(row[j]==231);
        }
        if(i==5) assert(std::abs(b[0]-b[800])<12);
        a[5]=0;b=image;
        assert(scan::process(b.data(),w,h,s,a) && b==image);
    }
    for(int i=1;i<=4;i++){
        int a[]={0,0,0,0,0,100};a[i]=70;
        auto b=image;
        assert(scan::process(b.data(),w,h,s,a) && b!=image);
        a[i]=101;assert(!scan::process(b.data(),w,h,s,a));
    }
    puts("8 presets, mix, 4 controls, stride, ink and shade checks passed");
}
