inherit ros_distro_${ROS_DISTRO}
inherit ros_component
inherit ros_insane_dev_so
inherit pkgconfig

DESCRIPTION = "A ROS package which provides video hardware acceleration capabilities on Qualcomm platform"
AUTHOR = "Jean Xiao <jianxiao@qti.qualcomm.com>"
ROS_AUTHOR = "Jean Xiao"
SECTION = "devel"
LICENSE = "BSD-3-Clause"
LIC_FILES_CHKSUM = "file://../LICENSE;md5=86fcc2294062130b497ba0ffff9f82fc"

ROS_CN = "qrb_ros_video"
ROS_BPN = "qrb_ros_video"

ROS_BUILD_DEPENDS = " \
    rclcpp \
    sensor-msgs \
    lib-mem-dmabuf \
    qrb-ros-transport-image-type \
    qrb-video-v4l2-lib \
    gstreamer1.0-plugins-base \
"

ROS_BUILDTOOL_DEPENDS = " \
    ament-cmake-auto-native \
"

ROS_EXPORT_DEPENDS = " \
    rclcpp \
"

ROS_BUILDTOOL_EXPORT_DEPENDS = ""

ROS_EXEC_DEPENDS = " \
    rclcpp \
    sensor-msgs \
    lib-mem-dmabuf \
    qrb-ros-transport-image-type \
    qrb-video-v4l2-lib \
    gstreamer1.0-plugins-base \
"

ROS_TEST_DEPENDS = " \
    ament-lint-auto \
    ament-lint-common \
    ament-cmake-copyright \
    ament-cmake-cpplint \
    ament-cmake-lint-cmake \
    ament-cmake-uncrustify \
    ament-cmake-xmllint \
    ament-cmake-cppcheck-native \
    ament-cmake-flake8-native \
    ament-cmake-pep257-native \
    ament-lint-cmake-native \
    ament-uncrustify-native \
    ament-xmllint-native \
    rclcpp-components \
"

DEPENDS = "${ROS_BUILD_DEPENDS} ${ROS_BUILDTOOL_DEPENDS}"
DEPENDS += "${ROS_EXPORT_DEPENDS} ${ROS_BUILDTOOL_EXPORT_DEPENDS} ${ROS_TEST_DEPENDS}"

RDEPENDS:${PN} += "${ROS_EXEC_DEPENDS}"

QRB_VIDEO_BRANCH = "stable/0.2.0"
QRB_VIDEO_BRANCH:qcom-robotics-autonomy-distro = "dev/robot-iq10"

SRCREV = "a493e1cb67d2375705a149d336de575e40b915ef"
SRCREV:qcom-robotics-autonomy-distro = "b12df71c6235f2e316d7d405b5e19cdd98e5d3ea"

SRC_URI = "git://github.com/quic-qrb-ros/qrb_ros_video.git;protocol=https;branch=${QRB_VIDEO_BRANCH} \
           "
S = "${UNPACKDIR}/${BP}/qrb_ros_video"

PV = "0.2.0"
PV:qcom-robotics-autonomy-distro = "0.2.0"

ROS_BUILD_TYPE = "ament_cmake"

inherit ros_${ROS_BUILD_TYPE}

EXTRA_OECMAKE:append = " -DBUILD_TESTING=ON"

inherit robotics-package
