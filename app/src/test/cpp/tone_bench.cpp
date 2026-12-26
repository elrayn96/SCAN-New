// g++ -O2 -std=c++17 -Iapp/src/main/cpp app/src/test/cpp/tone_bench.cpp
#include "tone.hpp"
#include <chrono>
#include <cstdio>
int main() {
    for (int w:{900,3000}) {
        int h=w*3/4;
        std::vector<uint8_t> b(w*h*4);
        int args[]={5,0,0,0,25,100};
        std::vector<double> ms;
        for (int i=0;i<22;i++){
            for(size_t j=0;j<b.size();++j) b[j]=(j%4==3)?255:uint8_t(j/4+i);
            auto start=std::chrono::steady_clock::now();
            if (!scan::process(b.data(),w,h,w*4,args)) return 1;
            auto dur=std::chrono::steady_clock::now()-start;
            if(i>=2) ms.push_back(std::chrono::duration<double,std::milli>(dur).count());
        }
        std::sort(ms.begin(),ms.end());
        printf("%dx%d p50 %.2f p95 %.2f ms\n",w,h,(ms[9]+ms[10])/2,ms[18]);
    }
}
