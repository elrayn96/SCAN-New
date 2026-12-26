#pragma once
#include <algorithm>
#include <cmath>
#include <cstdint>
#include <vector>

namespace scan {
// RGBA, straight opaque JPEG input. Preserve alpha and row padding.
// Options: preset, brightness, contrast, saturation, sharpness, mix.
inline bool process(uint8_t* data,int w,int h,int stride,const int* a) {
    if (!data || !a || w<1 || h<1 || w>32768 || h>32768 || stride<w*4 ||
        a[0]<0 || a[0]>7 || a[5]<0 || a[5]>100) return false;
    for(int i=1;i<=4;i++) if(a[i]<(i==4?0:-100) || a[i]>100) return false;
    int mode=a[0];
    if ((!mode || !a[5]) && !a[1] && !a[2] && !a[3] && !a[4]) return true;
    auto pixel=[&](int x,int y){return data+size_t(y)*stride+4*x;};
    auto light=[](const uint8_t* p){return (77*p[0]+150*p[1]+29*p[2]+128)>>8;};
    // Interpolate the local paper level between tile centres. Use a high
    // percentile instead of the maximum to limit the effect of specular spots.
    int step=std::max(8,std::max(w,h)/24), cols=(w+step-1)/step, rows=(h+step-1)/step;
    std::vector<float> paper(cols*rows,255);
    if(mode==1 || mode==3 || mode==5 || mode==6) {
        for(int j=0;j<rows;j++) for(int i=0;i<cols;i++) {
            int bins[256]={}, count=0;
            for(int y=j*step;y<std::min(h,(j+1)*step);y++)
                for(int x=i*step;x<std::min(w,(i+1)*step);x++){
                    bins[light(pixel(x,y))]++; count++;
                }
            int top=255, skip=count/10;
            while(top>0 && bins[top]<=skip) skip-=bins[top--];
            paper[j*cols+i]=float(top);
        }
    }
    auto level=[&](int x,int y){
        float u=std::clamp((x+.5f)/step-.5f,0.f,float(cols-1));
        float v=std::clamp((y+.5f)/step-.5f,0.f,float(rows-1));
        int i=int(u),j=int(v);
        auto row=[&](int r){
            float l=paper[r*cols+i],b=paper[r*cols+std::min(i+1,cols-1)];
            return l+(u-i)*(b-l);
        };
        return row(j)*(1-(v-j))+row(std::min(j+1,rows-1))*(v-j);
    };
    std::vector<int> above(w),line(w);
    for(int y=0;y<h;y++){
        for(int x=0;x<w;x++) line[x]=light(pixel(x,y));
        for(int x=0;x<w;x++){
            auto p=pixel(x,y);
            float l=line[x], bg=level(x,y);
            float detail=l-.25f*((y?above[x]:line[x])+line[std::max(x-1,0)]+
                line[std::min(x+1,w-1)]+light(pixel(x,std::min(h-1,y+1))));
            const float target=mode==6 ? 228.f : (mode==1 ? 247.f : 249.f);
            float gain=std::min(1.8f,target/std::max(1.f,bg));
            // Retain narrow strokes only when both banks are brighter and
            // the stroke continues in the perpendicular direction.
            bool stroke=false;
            if(mode==3 && bg-l>5){
                int left=line[std::max(0,x-1)], right=line[std::min(w-1,x+1)];
                int up=y?above[x]:line[x], down=light(pixel(x,std::min(h-1,y+1)));
                auto ridge=[&](int a,int b,int c,int d){
                    return std::min(a,b)-l>=5 && std::abs(c-l)<=4 && std::abs(d-l)<=4;
                };
                stroke=ridge(left,right,up,down)||ridge(up,down,left,right);
            }
            float rgb[3];
            for(int k=0;k<3;k++){
                float c=p[k], f=c;
                switch(mode){
                    case 1: f=c*(.30f+.70f*gain)+.06f*(l-bg); break;
                    case 2: f=l; break;
                    case 3: f=stroke || l<std::max(48.f,bg-std::max(10.f,.085f*bg))?0:255; break;
                    case 4: f=c+.28f*(c-l)+.09f*(l-128); break;
                    case 5: f=c*gain; break;
                    case 6: f=(c*gain-160)*1.25f+160+.18f*(c-l); break;
                    case 7: f=c+.08f*(c-l)+.05f*(l-128)+.18f*detail; break;
                }
                rgb[k]=c+(f-c)*a[5]*.01f;
            }
            float gray=(77*rgb[0]+150*rgb[1]+29*rgb[2])/256;
            for(int k=0;k<3;k++){
                float c=rgb[k]+(rgb[k]-gray)*a[3]*.01f;
                c=(c-128)*(1+a[2]*.01f)+128+a[1]*1.27f+detail*a[4]*.012f;
                p[k]=uint8_t(std::clamp(c+.5f,0.f,255.f));
            }
        }
        above.swap(line);
    }
    return true;
}
}
