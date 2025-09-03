cmake_minimum_required(VERSION 3.10)
project(eurolocker)

set(COMPROTOCOL_LIB_PATH ${CMAKE_SOURCE_DIR}/eurolocker)

add_library(comprotocol STATIC IMPORTED)
set_target_properties(
        comprotocol
        PROPERTIES IMPORTED_LOCATION
        ${COMPROTOCOL_LIB_PATH}/${ANDROID_ABI}/libcomprotocol.a
)

add_library(
        eurolocker
        SHARED
        eurolocker.cpp
)

find_library(
        log-lib
        log
)

include_directories(${CMAKE_SOURCE_DIR})

target_link_libraries(
        eurolocker
        comprotocol
        ${log-lib}
)