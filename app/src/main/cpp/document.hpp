#pragma once
#include <algorithm>
#include <array>
#include <cmath>
#include <cstdint>
#include <vector>

namespace scan {
struct Point { int x, y; };
struct Detection {
    std::array<float,8> corners{};
    float confidence = 0, light = 0, sharpness = 0;
};

// Linear-time connected edge components on a small luminance plane.
inline Detection detect(const uint8_t* y, int w, int h) {
    Detection best;
    if (!y || w < 20 || h < 20 || w > 512 || h > 512) return best;
    std::vector<uint8_t> edge(w*h);
    int light = 0;
    for (int j=1;j<h-1;++j) for (int i=1;i<w-1;++i) {
        int p=j*w+i;
        light+=y[p];
        int g=std::abs(y[p-1]-y[p+1])+std::abs(y[p-w]-y[p+w]);
        if (g>=22) edge[p]=std::min(255,g);
    }
    best.light=float(light)/((w-2)*(h-2));
    std::vector<int> queue;
    std::vector<bool> seen(w*h);
    for (int start=0;start<w*h;++start) {
        if (!edge[start] || seen[start]) continue;
        queue.clear();
        queue.push_back(start);
        seen[start]=true;
        std::array<Point,4> q;
        q.fill({start%w,start/w});
        for (size_t t=0;t<queue.size();++t) {
            int p=queue[t];
            Point a{p%w,p/w};
            if (a.x+a.y<q[0].x+q[0].y) q[0]=a;
            if (a.x-a.y>q[1].x-q[1].y) q[1]=a;
            if (a.x+a.y>q[2].x+q[2].y) q[2]=a;
            if (a.x-a.y<q[3].x-q[3].y) q[3]=a;
            for (int dx=-1;dx<=1;++dx) for (int dy=-1;dy<=1;++dy) {
                int n=p+dx+w*dy;
                if (edge[n] && !seen[n]) { seen[n]=true; queue.push_back(n); }
            }
        }
        if (queue.size()<size_t((w+h)/2)) continue;
        float area=0, support=0, sharp=0;
        bool valid=true;
        for(int k=0;k<4;k++) {
            Point a=q[k], b=q[(k+1)%4], c=q[(k+2)%4];
            int dx=b.x-a.x, dy=b.y-a.y;
            area+=a.x*b.y-a.y*b.x;
            if(dx*(c.y-b.y)-dy*(c.x-b.x)<w*h/40) { valid=false; break; }
            int hits=0;
            for(int s=1;s<=32;++s) {
                int x=a.x+dx*s/33, v=a.y+dy*s/33, peak=0;
                for(int i=std::max(0,x-2);i<=std::min(w-1,x+2);++i)
                    for(int j=std::max(0,v-2);j<=std::min(h-1,v+2);++j)
                        peak=std::max(peak,int(edge[j*w+i]));
                hits+=peak>0;
                sharp+=peak;
            }
            if(hits<24) valid=false;
            support+=hits;
        }
        area/=2*w*h;
        if(!valid || area<0.09f || area>0.97f) continue;
        float score=0.72f*support/128+0.28f*area;
        if(score<=best.confidence) continue;
        best.confidence=score;
        best.sharpness=sharp/128;
        for(int k=0;k<4;k++) {
            best.corners[k*2]=float(q[k].x)/(w-1);
            best.corners[k*2+1]=float(q[k].y)/(h-1);
        }
    }
    return best;
}
}
