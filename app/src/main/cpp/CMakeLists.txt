cmake_minimum_required(VERSION 3.22.1)

project(scan_native LANGUAGES CXX)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)
set(CMAKE_CXX_EXTENSIONS OFF)

add_library(
    scan_native
    SHARED
    native_bridge.cpp
)

target_compile_options(
    scan_native
    PRIVATE
    -Wall
    -Wextra
    -Wpedantic
)
target_link_libraries(scan_native PRIVATE jnigraphics)
