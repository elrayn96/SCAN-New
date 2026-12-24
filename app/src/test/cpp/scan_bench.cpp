// Build with -I pointing at the revision of document.hpp being measured.
#include "document.hpp"
#include <chrono>
#include <iostream>
#include <sys/resource.h>
using Quad=std::array<double,8>;
bool inside(const Quad& q,int x,int y) {
    for(int i=0;i<8;i+=2) {
        int n=(i+2)%8;
        if ((q[n]-q[i])*(y-q[i+1])<(q[n+1]-q[i+1])*(x-q[i])) return false;
    }
    return true;
}
int main(int argc,char**){
    constexpr int w=288,h=216;
    std::vector<double> times;
    int good=0,fp=0,found=0;
    double iou=0,err=0;
    for(int i=0;i<20;i++){
        Quad q={46,18,241,18,241,196,46,196};
        if(i==2) q={91,12,270,64,210,202,22,164};
        if(i==3) q={145,9,261,112,141,206,27,101};
        if(i==7) q={90,14,190,14,190,200,90,200};
        if(i==8) q={18,60,270,60,270,145,18,145};
        if(i==9) q={89,44,194,12,273,191,30,172};
        if(i==11) q={56,55,230,55,230,164,56,164}; // card
        if(i==12) q={24,30,260,30,260,184,24,184}; // open book
        if(i==15) q={-30,15,180,15,180,190,-30,190};
        std::vector<uint8_t> im(w*h);
        for(int y=0;y<h;y++) for(int x=0;x<w;x++){
            int bg=i==1?249:i==4?195:i==6?40+(x*17+y*9)%70:37;
            int paper=i==5?130+x/3:i==9?210-(x>155?69:0):211;
            int v=inside(q,x,y)?paper:bg;
            if(i<15 && inside(q,x,y) && x>105 && x<178 && y>70 && y<140 && y%12<2) v=42;
            if(i==16)v=110;
            if(i==17)v=(x%20<16 && y%19<14)?145:43;
            if(i==18)v=(x>80 && x<201 && y>58 && y<136)?20:64;
            if(i==19)v=(x+y)%15<6?110:150;
            if(i==10) v=inside(q,x,y)?209:201; // pale on pale
            if(i==12 && inside(q,x,y) && std::abs(x-146)<3)v=80;
            if(i==13) v=inside(q,x,y)?(x>68 && x<222 && y>42 && y<171?242:122):114;
            if(i==14) v=inside(q,x,y)?210:((x*37+y*79+x*y)%142+15);
            im[y*w+x]=v;
        }
        scan::Detection d;
        for(int j=0;j<30;j++){
            auto start=std::chrono::steady_clock::now();
            d=scan::detect(im.data(),w,h);
            times.push_back(std::chrono::duration<double,std::milli>(std::chrono::steady_clock::now()-start).count());
        }
        if(d.confidence<.70f) { std::cout<<i<<" -\n";continue; }
        if(i>=15){fp++;std::cout<<i<<" false positive\n";continue;}
        found++;
        Quad p;
        for(int k=0;k<8;k++) p[k]=d.corners[k]*(k%2?h-1:w-1);
        double best=1;
        for(int shift=0;shift<8;shift+=2){
            double e=0;
            for(int k=0;k<8;k+=2)e+=std::hypot(p[k]-q[(k+shift)%8],p[k+1]-q[(k+shift)%8+1]);
            best=std::min(best,e/(4*std::hypot(w,h)));
        }
        int both=0,either=0;
        for(int y=0;y<h;y++)for(int x=0;x<w;x++){
            bool a=inside(q,x,y),b=inside(p,x,y);
            both+=a&&b;either+=a||b;
        }
        double ratio=double(both)/either;
        good+=ratio>=.85;
        iou+=ratio;err+=best;
        std::cout<<i<<" "<<ratio<<" "<<best<<"\n";
    }
    std::sort(times.begin(),times.end());
    rusage usage{};getrusage(RUSAGE_SELF,&usage);
    std::cout<<"TP/15 "<<good<<" FP/5 "<<fp<<" IoU/15 "<<iou/15<<" error matched "<<err/std::max(1,found)
             <<" p50/p95 ms "<<times[300]<<" "<<times[569]<<" RSS KiB "<<usage.ru_maxrss<<"\n";
    return argc>1 && (good!=15 || fp || err>0.05) ? 1 : 0;
}
