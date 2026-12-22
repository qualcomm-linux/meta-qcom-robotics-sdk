inherit ros_distro_${ROS_DISTRO}
inherit ros_component
inherit ros_insane_dev_so

ROS_BUILD_TYPE = "ament_cmake"

inherit ros_${ROS_BUILD_TYPE}
inherit robotics-package

DESCRIPTION = "QRB ROS colorspace convert on Qualcomm robotics platforms"
AUTHOR = "Vito Wang <wantao@qti.qualcomm.com>"
ROS_AUTHOR = "Vito Wang"
SECTION = "devel"
LICENSE = "BSD-3-Clause"
LIC_FILES_CHKSUM = "file://../LICENSE;md5=86fcc2294062130b497ba0ffff9f82fc"

ROS_CN = "qrb_ros_colorspace_convert"
ROS_BPN = "qrb_ros_colorspace_convert"

ROS_BUILD_DEPENDS = " \
    rclcpp \
    rclcpp-components \
    sensor-msgs \
    std-msgs \
    qrb-colorspace-convert-lib \
    qrb-ros-transport-image-type \
"

ROS_BUILDTOOL_DEPENDS = " \
    ament-cmake-auto-native \
    ament-cmake-ros-native \
"

ROS_EXPORT_DEPENDS = ""

ROS_BUILDTOOL_EXPORT_DEPENDS = ""

ROS_EXEC_DEPENDS = " \
    rclcpp \
    rclcpp-components \
    ros2launch \
    sensor-msgs \
    std-msgs \
    qrb-colorspace-convert-lib \
    qrb-ros-transport-image-type \
"

DEPENDS = "${ROS_BUILD_DEPENDS} ${ROS_BUILDTOOL_DEPENDS}"
DEPENDS += "${ROS_EXPORT_DEPENDS} ${ROS_BUILDTOOL_EXPORT_DEPENDS}"

RDEPENDS:${PN} += "${ROS_EXEC_DEPENDS}"

QRB_COLORSPACE_BRANCH = "stable/1.0.0-opengles"
QRB_COLORSPACE_BRANCH:qcom-robotics-autonomy-distro = "dev/robot-iq10"

SRCREV = "a18e6afae5b5956d97d8d548ed84904482fa8b2b"
SRCREV:qcom-robotics-autonomy-distro = "65384034804b21450859f2e0795e6bbbad2b361d"

SRC_URI = "git://github.com/quic-qrb-ros/qrb_ros_color_space_convert.git;protocol=https;branch=${QRB_COLORSPACE_BRANCH}"
S = "${UNPACKDIR}/${PN}-${PV}/qrb_ros_colorspace_convert"
