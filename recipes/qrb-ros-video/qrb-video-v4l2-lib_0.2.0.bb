inherit pkgconfig cmake

DESCRIPTION = "A hardware accelerated library implementing video encoding and decoding based on V4L2."
AUTHOR = "Jean Xiao <quic_jianxiao@quicinc.com>"
ROS_AUTHOR = "Jean Xiao"
SECTION = "devel"
LICENSE = "BSD-3-Clause"
LIC_FILES_CHKSUM = "file://../LICENSE;md5=86fcc2294062130b497ba0ffff9f82fc"

PV = "0.2.0"

DEPENDS = "glog gflags"
DEPENDS += "gstreamer1.0"
DEPENDS += "gstreamer1.0-plugins-base"

SRC_URI = "git://github.com/quic-qrb-ros/qrb_ros_video.git;protocol=https;branch=stable/0.2.0"

SRCREV = "a493e1cb67d2375705a149d336de575e40b915ef"
S = "${UNPACKDIR}/${BP}/qrb_video_v4l2_lib"

FILES:${PN}-dev += "${datadir}"
