# Fix 1: CMakeModules/CompilerSettings.cmake hard-codes -std=c++11 via
# add_definitions() for GCC/Clang.  Eigen 5.x in the sysroot requires
# at least C++14 and emits a hard #error otherwise.
# CMAKE_CXX_STANDARD=14 is set here so CMake enforces the standard;
# the patch removes the conflicting add_definitions(-std=c++11) calls.
#
# Fix 2: convex-inl.h and taylor_model-inl.h use assert() without
# #include <cassert>.  GCC 16 / libstdc++ 16 no longer pulls it in
# transitively.
#
# Fix 3: fcl-targets.cmake bakes the recipe-sysroot absolute path of
# Eigen3 headers into INTERFACE_*_INCLUDE_DIRECTORIES, which Yocto QA
# rejects as a buildpaths violation.  Cleaned up in do_install:append.

FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

SRC_URI += "file://0001-fix-gcc16-libstdcxx16-compat.patch"

EXTRA_OECMAKE += "-DCMAKE_CXX_STANDARD=14 -DCMAKE_CXX_STANDARD_REQUIRED=ON"

# Fix 3: remove the sysroot-rooted eigen3 paths from the installed
# fcl-targets.cmake so it contains no host-absolute paths.
# Downstream consumers find Eigen3 via their own find_package(Eigen3).
do_install:append() {
    targets_cmake="${D}${libdir}/cmake/fcl/fcl-targets.cmake"
    if [ -f "${targets_cmake}" ]; then
        # Remove the leading "…/recipe-sysroot/…/eigen3;" entry from
        # INTERFACE_INCLUDE_DIRECTORIES (always the first semicolon-separated
        # entry, surrounded by double-quotes on both sides)
        sed -i 's|"[^"]*recipe-sysroot[^;]*eigen3;|"|g' "${targets_cmake}"
        # Remove the entire INTERFACE_SYSTEM_INCLUDE_DIRECTORIES line which
        # contains only the sysroot eigen3 path
        sed -i '/INTERFACE_SYSTEM_INCLUDE_DIRECTORIES.*recipe-sysroot/d' "${targets_cmake}"
    fi
}
