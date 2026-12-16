inherit ros_distro_${ROS_DISTRO}
inherit ros_component

DESCRIPTION = "Robot base manager shared library"
LICENSE          = "BSD-3-Clause-Clear"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/BSD-3-Clause-Clear;md5=7a434440b651f4a472ca93716d01033a"

# ros build time dependency start
ROS_BUILD_DEPENDS = " \
    libqrc \
"

ROS_BUILDTOOL_DEPENDS = " \
    ament-cmake-auto-native \
    ament-cmake-ros-native \
"

ROS_EXPORT_DEPENDS = ""
ROS_BUILDTOOL_EXPORT_DEPENDS = ""
# build time dependency end

# ros runtime dependency start
ROS_EXEC_DEPENDS = " \
    libqrc \
"
# ros runtime dependency end

ROS_TEST_DEPENDS = ""

DEPENDS = "${ROS_BUILD_DEPENDS} ${ROS_BUILDTOOL_DEPENDS}"
DEPENDS += "${ROS_EXPORT_DEPENDS} ${ROS_BUILDTOOL_EXPORT_DEPENDS}"

RDEPENDS:${PN} += "${ROS_EXEC_DEPENDS}"

QRB_ROBOT_BASE_BRANCH = "main"
QRB_ROBOT_BASE_BRANCH:qcom-robotics-autonomy-distro = "dev/robot-iq10"

SRC_URI = "git://github.com/qualcomm-qrb-ros/qrb_ros_robot_base.git;protocol=https;branch=${QRB_ROBOT_BASE_BRANCH} \
"
S = "${UNPACKDIR}/${BP}/qrb_robot_base_manager"

SRCREV = "3b71c18c5a64d6b1e147501e1d7677f4ae62baa3"
SRCREV:qcom-robotics-autonomy-distro = "b25e8b75866b4a7c8884c936bde0aabbc0e795eb"

# define the build type : ament_cmake, ament_python, cmake etc...
ROS_BUILD_TYPE = "ament_cmake"

inherit ros_${ROS_BUILD_TYPE}
inherit robotics-package

INSANE_SKIP:${PN} += "buildpaths"

EXTRA_OECMAKE += "${@oe.utils.conditional('DEBUG_BUILD','1',' -DENABLE_TEST=1 -DODOM_DATA_TEST=1','',d)}"

