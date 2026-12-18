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
    for(int i=0;i<15;i++){
        Quad q={46,18,241,18,241,196,46,196};
        if(i==2) q={91,12,270,64,210,202,22,164};
        if(i==3) q={145,9,261,112,141,206,27,101};
        if(i==7) q={90,14,190,14,190,200,90,200};
        if(i==8) q={18,60,270,60,270,145,18,145};
        if(i==9) q={89,44,194,12,273,191,30,172};
        if(i==10) q={-30,15,180,15,180,190,-30,190};
        std::vector<uint8_t> im(w*h);
        for(int y=0;y<h;y++) for(int x=0;x<w;x++){
            int bg=i==1?249:i==4?195:i==6?40+(x*17+y*9)%70:37;
            int paper=i==5?130+x/3:i==9?210-(x>155?69:0):211;
            int v=inside(q,x,y)?paper:bg;
            if(i<10 && inside(q,x,y) && x>105 && x<178 && y>70 && y<140 && y%12<2) v=42;
            if(i==11)v=110;
            if(i==12)v=(x%20<16 && y%19<14)?145:43;
            if(i==13)v=(x>80 && x<201 && y>58 && y<136)?20:64;
            if(i==14)v=(x+y)%15<6?110:150;
            im[y*w+x]=v;
        }
        scan::Detection d;
        for(int j=0;j<30;j++){
            auto start=std::chrono::steady_clock::now();
            d=scan::detect(im.data(),w,h);
            times.push_back(std::chrono::duration<double,std::milli>(std::chrono::steady_clock::now()-start).count());
        }
        if(d.confidence<.70f) { std::cout<<i<<" -\n";continue; }
        if(i>=10){fp++;std::cout<<i<<" false positive\n";continue;}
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
    std::cout<<"TP/10 "<<good<<" FP/5 "<<fp<<" IoU/10 "<<iou/10<<" error matched "<<err/std::max(1,found)
             <<" p50/p95 ms "<<times[225]<<" "<<times[427]<<" RSS KiB "<<usage.ru_maxrss<<"\n";
    return argc>1 && (good!=10 || fp || err>0.05) ? 1 : 0;
}
