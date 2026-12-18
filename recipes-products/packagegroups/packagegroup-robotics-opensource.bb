# Copyright (c) 2025 Qualcomm Innovation Center, Inc. All rights reserved.
# SPDX-License-Identifier: BSD-3-Clause-Clear

# IMPORTANT: All packages in this group must have OPEN-SOURCE CODE
# and OPEN-SOURCE DEPENDENCIES only. No proprietary components are allowed.
# If a package has open-source code but depends on proprietary components,
# it should be placed in packagegroup-oss-with-prop-deps.bb instead.

DESCRIPTION = "Collection of open-source robotics packages from various communities. Includes Qualcomm open-source robotics projects, sample applications, and third-party robotics software. All packages are fully open-source with no proprietary dependencies."
SUMMARY = "Open-source robotics packages from the community"
LICENSE = "BSD-3-Clause-Clear"

PACKAGE_ARCH = "${MACHINE_ARCH}"
inherit packagegroup
inherit rdepends-collector

ROBOTICS_SDK_CORE = ""

# Robotics SDK core components shared across platforms.
ROBOTICS_SDK_CORE:append:qcom-robotics-autonomy-distro = " \
    plugin-discovery \
    plugin-discovery-platform-config \
"

# If it is robotics feature, Please place all of them under this variable.
# About qualcomm-qrb-ros information, Please refer to https://github.com/qualcomm-qrb-ros.
QUALCOMM_QRB_ROS = " \
    ocr-service \
    lib-mem-dmabuf \
    dmabuf-transport \
    dmabuf-transport-test \
    qrb-ros-transport-image-type \
    qrb-ros-transport-imu-type \
    qrb-ros-transport-point-cloud2-type \
    qrb-ros-transport-test \
    qrb-sensor-client \
    qrb-ros-system-monitor \
    qrb-ros-system-monitor-interfaces \
    qrb-ros-docker \
    libqrc \
    libqrc-udriver \
    qrb-robot-base-manager \
    qrb-ros-robot-base-keyboard \
    qrb-ros-robot-base-msgs \
    qrb-ros-robot-base-urdf \
    qrb-ros-robot-base \
    qrb-ros-benchmark \
    qrb-ros-slam-msgs \
    qrb-ros-amr-msgs \
    qrb-ros-navigation-msgs \
    qrb-amr-manager \
    qrb-follow-path-manager \
    qrb-ros-amr \
    qrb-ros-follow-path \
    qrb-ros-nn-inference \
    qrb-ros-cv-tensor-common-process \
    qrb-ros-yolo-process \
"

# If it is qrb ros sample, Please place all of them under this variable.
# About qrb ros sample introduction, Please refer to https://github.com/qualcomm-qrb-ros/qrb_ros_samples.
QRB_ROS_SAMPLE = " \
    simulation-sample-amr-simple-motion \
    sample-remote-assistant \
    simulation-sample-pick-and-place \
"

# If you do not work within the above two organizations and are preparing to merge your code into the Qualcomm Linux Intelligence Robotics Image,
# please place it in the following variable.
EXTERNAL_OPENSOURCE = " \
    rplidar-ros2 \
    orbbec-camera \
    xsens-mti-ros2-driver \
    cartographer \
    cartographer-ros \
    nav2-bringup \
"

EXTERNAL_OPENSOURCE:append:qcom-robotics-autonomy-distro = " \
    livox-ros-driver2 \
    ranger-ros2 \
    librealsense2 \
    realsense2-camera-msgs \
    realsense2-camera \
"

ROS_GST_BRIDGE = " \
    ros-gst-bridge-audio-msgs \
    ros-gst-bridge-msgs \
    ros-gst-bridge \
    ros-gst-bridge-pipeline \
    ros-gst-bridge-pipeline-plugins \
"

ROBOTICS_REQUIRED_TOOLS = " \
    chrony                  \
    chronyc                 \
"

RDEPENDS:${PN} = "           \
    ${ROBOTICS_SDK_CORE}     \
    ${QUALCOMM_QRB_ROS}      \
    ${QRB_ROS_SAMPLE}        \
    ${EXTERNAL_OPENSOURCE}   \
    ${ROBOTICS_REQUIRED_TOOLS} \
"
