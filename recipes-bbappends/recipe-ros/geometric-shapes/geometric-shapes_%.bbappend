FILESEXTRAPATHS:prepend := "${THISDIR}/${BPN}:"

# Octomap version-range fix, locked to the 2.3.2-1 source.
#
# meta-ros2-jazzy ships geometric-shapes 2.3.2-1 for qcom-robotics-autonomy-distro
# (sa8797 / IQ-10, meta-ros @ c671acf8), whose CMakeLists still pins
#   find_package(octomap 1.9.7...<1.10.0 REQUIRED)
# and must be widened to <1.11.0 to build against the octomap in that stack.
#
# The robotics distros (iq-8275/iq-9075/ventuno, meta-ros @ 95c08773) build
# geometric-shapes 2.3.4-1, where upstream removed the octomap dependency
# (geometric-shapes#269): there the patch is unnecessary and does not apply.
#
# The gate is a PV test rather than a dedicated geometric-shapes_2.3.2-1.bbappend
# because that version is absent from the robotics meta-ros, which would make a
# version-named append a dangling (fatal) append in the robotics build.
SRC_URI:append = " ${@'file://0001-build-set-octomap-version-to-1.11.0.patch' if d.getVar('PV') == '2.3.2-1' else ''}"

# Fix QA Issue [buildpaths]: CMake export files contain TMPDIR references
# The correct approach is to use CMAKE_FIND_ROOT_PATH, not to strip STAGING_DIR_HOST
do_install:append() {
    # Clean up CMake export files to use relocatable paths
    if [ -d ${D}${ros_prefix}/share/${ROS_BPN}/cmake ]; then
        bbnote "Fixing CMake config files in ${D}${ros_prefix}/share/${ROS_BPN}/cmake"
        find ${D}${ros_prefix}/share/${ROS_BPN}/cmake -name '*.cmake' -type f | while read cmake_file; do
            bbnote "Processing: $cmake_file"

            # Directly replace STAGING_DIR_HOST + ros_prefix with ${_IMPORT_PREFIX}
            sed -i "s|${STAGING_DIR_HOST}${ros_prefix}|\${_IMPORT_PREFIX}|g" "$cmake_file"
            
            # Clean up any remaining STAGING_DIR_HOST references
            sed -i "s|${STAGING_DIR_HOST}||g" "$cmake_file"
            
            # # Remove absolute /usr paths for include directories (from host system)
            sed -i 's|/usr/include/eigen3;||g' "$cmake_file"
            sed -i 's|/usr/include;||g' "$cmake_file"

            # # Remove absolute /usr/lib paths - these will be found by CMake's find_library
            # # Pattern: /usr/lib/libXXX.so → libXXX.so (keep library name only)
            sed -i 's|/usr/lib/\(lib[^;"]*\.so[^;"]*\)|\1|g' "$cmake_file"
            sed -i 's|;/usr/lib;|;|g' "$cmake_file"
            sed -i 's|;/usr/lib"|;"|g' "$cmake_file"
        done
    fi
}