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
    bool frameEvidence = false;
};

// Linear-time connected edge components on a small luminance plane.
inline Detection evaluate(const uint8_t* y, int w, int h) {
    Detection best;
    if (!y || w < 20 || h < 20 || w > 512 || h > 512) return best;
    thread_local std::vector<uint8_t> edge,seen;
    thread_local std::vector<int> queue;
    edge.assign(w*h,0);
    int light = 0, strong = 0, weak = 0;
    for (int j=1;j<h-1;++j) for (int i=1;i<w-1;++i) {
        int p=j*w+i;
        light+=y[p];
        int g=std::abs(y[p-1]-y[p+1])+std::abs(y[p-w]-y[p+w]);
        edge[p]=std::min(255,g);
        strong+=g>=13;
        weak+=g>=6 && g<13;
    }
    best.light=float(light)/((w-2)*(h-2));
    // A second, filled-region hypothesis separates paper from a textured surround.
    // In sparse scenes trace faint outlines separately from strong print.
    const bool sparse=strong<w*h/10 && weak>=(w+h)/2 && weak<w*h/6;
    float bestArea=0;
    for(int pass=0;pass<(sparse?3:2);pass++) {
        seen.assign(w*h,0);
        auto candidate = [&](int p) {
            if(pass==2) return edge[p]>=6 && edge[p]<13;
            return pass==1 ? y[p] > best.light+5 : edge[p]>=13;
        };
        for (int start=0;start<w*h;++start) {
            if (seen[start] || !candidate(start)) continue;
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
                if(a.x==0 || a.y==0 || a.x==w-1 || a.y==h-1) continue;
                for (int dx=-1;dx<=1;++dx) for (int dy=-1;dy<=1;++dy) {
                    int n=p+dx+w*dy;
                    if (!seen[n] && candidate(n)) { seen[n]=true; queue.push_back(n); }
                }
            }
            if (queue.size()<size_t((w+h)/2)) continue;
            // Four diagonal extrema can coincide on rotated paper. Also try extrema
            // along sensor axes, retaining the same clockwise winding.
            for(int axis=0;axis<2;axis++){
                if(axis) {
                    q.fill({start%w,start/w});
                    for(int pos:queue) {
                        Point a{pos%w,pos/w};
                        if(a.y<q[0].y)q[0]=a;
                        if(a.x>q[1].x)q[1]=a;
                        if(a.y>q[2].y)q[2]=a;
                        if(a.x<q[3].x)q[3]=a;
                    }
                }
                float area=0, support=0, sharp=0, contrast=0, continuity=0;
                int brighter=0,darker=0, framed=0;
                bool valid=true;
                for(int k=0;k<4;k++) {
                    Point a=q[k], b=q[(k+1)%4], c=q[(k+2)%4];
                    int dx=b.x-a.x, dy=b.y-a.y;
                    area+=a.x*b.y-a.y*b.x;
                    if(dx*(c.y-b.y)-dy*(c.x-b.x)<w*h/40) { valid=false; break; }
                    if(a.x<3 || a.y<3 || a.x>=w-3 || a.y>=h-3){valid=false;break;}
                    int hits=0, run=0, gap=0, pos=0, neg=0, rim=0;
                    float length=std::hypot(float(dx),float(dy));
                    int nx=std::lround(-3*dy/length), ny=std::lround(3*dx/length);
                    for(int s=1;s<=32;++s) {
                        int x=a.x+dx*s/33, v=a.y+dy*s/33, peak=0;
                        for(int i=std::max(0,x-2);i<=std::min(w-1,x+2);++i)
                            for(int j=std::max(0,v-2);j<=std::min(h-1,v+2);++j)
                                peak=std::max(peak,int(edge[j*w+i]));
                        auto sample=[&](int sign) {
                            return int(y[std::clamp(v+sign*ny,0,h-1)*w+std::clamp(x+sign*nx,0,w-1)]);
                        };
                        int delta=sample(1)-sample(-1);
                        // A dark band bounded by lighter surfaces on both sides,
                        // observed from either the inner or outer contour.
                        int direction = delta>0 ? -1 : 1;
                        int band = sample(direction);
                        if (band<48 && sample(-direction)>band+48 && sample(5*direction)>band+48) ++rim;
                        int floor=pass==2?6:10;
                        pos+=delta>=floor;
                        neg+=delta<=-floor;
                        contrast+=std::min(1.f,std::abs(delta)/60.f);
                        if(peak>=(pass==2?6:13) && std::abs(delta)>=floor){hits++;run=0;}
                        else gap=std::max(gap,++run);
                        sharp+=peak;
                    }
                    if(hits<23 || gap>7 || std::max(pos,neg)<21){valid=false;break;}
                    if (rim>=24) ++framed;
                    brighter+=pos; darker+=neg;
                    continuity+=1-gap/32.f;
                    support+=hits;
                }
                area/=2*w*h;
                if (framed==4) { best.frameEvidence=true; continue; }
                if(!valid || area<0.13f || area>0.97f) continue;
                if(std::max(brighter,darker)<94) continue;
                // Small dark panels are ambiguous. Keep the manual path instead.
                if(darker>brighter && area<.24f) continue;
                float score=.42f*support/128+.18f*continuity/4+.16f*contrast/128+
                    .14f*std::min(1.f,area/.55f)+.10f*std::max(brighter,darker)/128;
                if(pass==2) {
                    // Only replace an inner panel when all four old corners are contained.
                    if(support<124 || continuity<3.6f || brighter<124) continue;
                    if(bestArea>0) {
                        if(area<bestArea*1.15f) continue;
                        for(int j=0;j<4;j++) for(int k=0;k<4;k++) {
                            Point a=q[k], b=q[(k+1)%4];
                            float x=best.corners[2*j]*(w-1), v=best.corners[2*j+1]*(h-1);
                            if((b.x-a.x)*(v-a.y)<(b.y-a.y)*(x-a.x)) valid=false;
                        }
                        if(!valid) continue;
                    }
                    score=std::min(score,.76f); // manual shutter only
                } else if(score<=best.confidence) continue;
                bestArea=area;
                // Keep the top-left first even when the axis proposal starts at top-right.
                auto first=std::min_element(q.begin(),q.end(),[](Point a,Point b){
                    return a.x+a.y<b.x+b.y;
                });
                std::rotate(q.begin(),first,q.end());
                best.confidence=score;
                best.sharpness=sharp/128;
                for(int k=0;k<4;k++) {
                    best.corners[k*2]=float(q[k].x)/(w-1);
                    best.corners[k*2+1]=float(q[k].y)/(h-1);
                }
            }
        }
    }
    return best;
}

// For an unresolved, noisy frame compare the means of opposing 2x2 then 4x4 cells.
// Area reduction averages sensor noise while preserving the outer step.
inline Detection detect(const uint8_t* y,int w,int h) {
    auto d=evaluate(y,w,h);
    if(d.frameEvidence || d.confidence>=.70f || !y || w<80 || h<80 || w>512 || h>512) return d;
    auto recover = [&](int block) -> Detection {
        int a=w/block,b=h/block;
        thread_local std::vector<uint8_t> reduced;
        reduced.resize(a*b);
        for(int j=0;j<b;j++) for(int i=0;i<a;i++) {
            auto p=y+block*(j*w+i);
            int sum=0;
            for(int row=0;row<block;++row) for(int col=0;col<block;++col) sum+=p[row*w+col];
            reduced[j*a+i]=(sum+block*block/2)/(block*block);
        }
        // Increase local separation on a dim page without saturating a bright scene.
        const int centre=int(d.light);
        for(auto& v:reduced) v=uint8_t(std::clamp(128+3*(int(v)-centre),0,255));
        auto candidate=evaluate(reduced.data(),a,b);
        if(candidate.confidence<.70f) return d;
        for(int k=0;k<8;k++){
            int size=k%2?h:w;
            candidate.corners[k]=(candidate.corners[k]*block*(size/block-1)+.5f*(block-1))/(size-1);
        }
        // Recheck every side against unamplified pixels, including the ends.
        for(int k=0;k<8;k+=2) {
            auto q=candidate.corners;
            float x=q[k]*(w-1),v=q[k+1]*(h-1);
            float dx=q[(k+2)%8]*(w-1)-x,dy=q[(k+3)%8]*(h-1)-v;
            float length=std::hypot(dx,dy);
            if(length<1) return d;
            int hits=0;
            for(int t=1;t<=24;t++){
                int i=std::lround(x+dx*t/25),j=std::lround(v+dy*t/25);
                auto mean=[&](int side) {
                    int u=i-std::lround(side*dy/length),r=j+std::lround(side*dx/length);
                    int total=0;
                    for(int l=-1;l<=1;l++) for(int m=-1;m<=1;m++)
                        total+=y[std::clamp(r+l,0,h-1)*w+std::clamp(u+m,0,w-1)];
                    return total;
                };
                hits+=mean(3)-mean(-3)>=36;
            }
            if(hits<22) return d;
        }
        candidate.light=d.light;
        candidate.confidence=std::min(candidate.confidence,.76f);
        return candidate;
    };
    auto result=recover(2);
    if (result.confidence>=.70f || w<120 || h<120) return result;
    result=recover(4);
    if (result.confidence>=.70f) return result;
    result=recover(3);
    if (result.confidence>=.70f || w<160 || h<160) return result;
    return recover(5);
}
}
