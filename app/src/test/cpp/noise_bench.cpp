// Separate deterministic stress set. Run unchanged against each header.
#include "document.hpp"
#include <iostream>
#include <random>
int main() {
    constexpr int w=288,h=216;
    std::mt19937 rng(17123);
    std::vector<uint8_t> image(w*h);
    for (int contrast : {8,20,80,0}) {
        int hits=0,miss=0,wrong=0;
        for(int n=0;n<60;n++) {
            int x0=25+rng()%35,x1=220+rng()%35,y0=15+rng()%20,y1=180+rng()%20;
            int skew=int(rng()%41)-20;
            for(int y=0;y<h;y++) for(int x=0;x<w;x++){
                int u=x-skew*(y-y0)/(y1-y0);
                bool paper=contrast && u>=x0 && u<=x1 && y>=y0 && y<=y1;
                int v=125+x/12+int(rng()%(3+2*(n%5)))-n%5;
                if(paper) {
                    v+=contrast;
                    if(u>x0+20 && u<x1-20 && y>y0+18 && y<y1-18 && y%12<2)v=50;
                }
                image[y*w+x]=uint8_t(v);
            }
            auto d=scan::detect(image.data(),w,h);
            if(d.confidence<.70f){miss++;continue;}
            int expected[]={x0,y0,x1,y0,x1+skew,y1,x0+skew,y1};
            bool ok=contrast!=0;
            for(int j=0;j<8;j++)
                if(std::abs(d.corners[j]*(j%2?h-1:w-1)-expected[j])>5)ok=false;
            if(ok)hits++;else wrong++;
        }
        std::cout<<"contrast "<<contrast<<" correct "<<hits<<" absent "<<miss<<" wrong "<<wrong<<"\n";
    }
}
