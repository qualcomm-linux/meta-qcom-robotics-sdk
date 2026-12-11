# Copyright (c) Qualcomm Technologies, Inc. and/or its subsidiaries.
# SPDX-License-Identifier: BSD-3-Clause-Clear
#
# Hook that builds the nodes from qrb_qcnodes, and the IPC Adapter Node of
# qrb_ros_adapter, as part of the qcnode build and links them into
# libQCNode.so. qrb_contracts (buffer descriptors and protobuf
# schemas) is built and installed from source as well.
#
# It is injected by qcnode_%.bbappend through
#   -DCMAKE_PROJECT_qcnode_INCLUDE=<this file>
# so that the qcnode sources do not have to be patched. CMake runs this file
# right after project(qcnode).

# qrb_contracts is added as a subdirectory so that its own install rules apply:
# the buffer descriptor headers (QRB/...), the generated protobuf headers
# (qrb/contract/...pb.h), the .proto schemas, libqrb_contracts_proto and the
# qrb_contracts CMake package are all installed together with qcnode.
if( QRB_CONTRACTS_SOURCE_DIR )
    if( NOT EXISTS ${QRB_CONTRACTS_SOURCE_DIR}/CMakeLists.txt )
        message( FATAL_ERROR "QRB_CONTRACTS_SOURCE_DIR is invalid: '${QRB_CONTRACTS_SOURCE_DIR}'" )
    endif()
    message( STATUS "qrb_qcnodes: adding qrb_contracts from ${QRB_CONTRACTS_SOURCE_DIR}" )
    add_subdirectory( ${QRB_CONTRACTS_SOURCE_DIR} ${CMAKE_BINARY_DIR}/qrb_contracts )
    # Make the descriptor headers visible to the node directories added below,
    # without linking the proto library into them.
    include_directories( ${QRB_CONTRACTS_SOURCE_DIR}/include )
endif()

# Add QCNodes and QCNodeSamples into unified library libQCNode.so/libQCNodeSample.so.
if( QRB_QCNODES_SOURCE_DIR )
    add_subdirectory( "${QRB_QCNODES_SOURCE_DIR}" ${CMAKE_BINARY_DIR}/qrb_qcnodes )
    set( QRB_QCNODES_TARGETS
        QCNodeDemo
        QCNodeImu
        QCNodeLidar
        QCNodeRealSense
        QCNodeRobotBase
        QCNodeRobotBaseAgilexRanger
    )
    if( QRB_QCNODES_TARGETS )
        string( REPLACE ";" " " _libs "${QRB_QCNODES_TARGETS}" )
        cmake_language( EVAL CODE "
            cmake_language( DEFER DIRECTORY ${CMAKE_SOURCE_DIR}
                CALL target_link_libraries QCNode PUBLIC ${_libs} )" )
    endif()
endif()

# The HCM IPC Adapter Node of qrb_ros_adapter, OBJECT library QCNodeIpcAdapter.
# Its directory also adds SampleIpcAdapter, and the HCM side of the end-to-end
# test (SampleStreamProbe with HcmStreamProbeNode), to QCNodeSample, and installs
# the qrb_hcm_ipc_adapter CMake package (headers, and libQCNode.so as the
# library).
if( QRB_ROS_ADAPTER_SOURCE_DIR )
    if( NOT EXISTS ${QRB_ROS_ADAPTER_SOURCE_DIR}/hcm_ipc_adapter/CMakeLists.txt )
        message( FATAL_ERROR "QRB_ROS_ADAPTER_SOURCE_DIR is invalid: '${QRB_ROS_ADAPTER_SOURCE_DIR}'" )
    endif()
    message( STATUS "qrb_qcnodes: adding the IPC Adapter Node from ${QRB_ROS_ADAPTER_SOURCE_DIR}" )
    add_subdirectory( ${QRB_ROS_ADAPTER_SOURCE_DIR}/hcm_ipc_adapter
                      ${CMAKE_BINARY_DIR}/qrb_ros_adapter/hcm_ipc_adapter )
    cmake_language( DEFER DIRECTORY ${CMAKE_SOURCE_DIR} CALL target_link_libraries
        QCNode PUBLIC QCNodeIpcAdapter )
endif()
