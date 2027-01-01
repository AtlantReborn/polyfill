#version 330

uniform sampler2D SceneSampler;
uniform sampler2D DepthSampler;

layout(std140) uniform Data {
    mat4 v0;
    mat4 v1;
    mat4 v2;
    mat4 v3;
    ivec4 v4;
    vec4 v5[320];
};

in vec2 texCoord;

out vec4 fragColor;

const int v6 = 64;
const float v7 = 6.0;
const float v8 = 0.02;
const float v9 = 0.95;
const vec3 v10 = vec3(1.0, 1.0, 0.7);
const int v11 = 16;
const float v12 = 1.2;
const float v13 = 0.3;
const float v14 = 1.5;
const float v15 = 1.0;
const float v16 = 0.95;
const float v17 = 2.5;
const float v18 = 0.26;
const float v19 = 0.03;
const float v20 = 0.75;
const float v21 = 0.35;
const float v22 = 0.5;

ivec2 v23;
float v148;
int v149;
vec3 v24;
mat3 v25;

vec3 f0(ivec2 v26) {
    v26 = clamp(v26, ivec2(0), v23 - ivec2(1));
    float v27 = texelFetch(DepthSampler, v26, 0).r;
    vec2 v28 = vec2(v26) + 0.5;
    if (v149 > 1) v28 = (floor(v28 * v148) + 0.5) / v148;
    v28 /= vec2(v23);
    float v29 = (v4.y & 1) != 0 ? v27 : v27 * 2.0 - 1.0;
    vec4 v30 = v1 * vec4(v28 * 2.0 - 1.0, v29, 1.0);
    return v30.xyz / v30.w;
}

vec3 f1(vec3 v30) {
    return (v3 * vec4(v30, 1.0)).xyz;
}

vec3 f2(vec3 v31) {
    return (v2 * vec4(v31, 1.0)).xyz;
}

float f3(vec3 v30) {
    return length(v25 * v30) / length(v30);
}

float f4(vec3 v32, vec3 v33) {
    vec3 v27 = v33 - v32;
    float v34 = length(v27);
    float v35 = v13 / v34;
    float v36 = 1.0 - v14 / v34;
    if (v36 <= v35) return 1.0;
    float v37 = fract(52.9829189 * fract(dot(gl_FragCoord.xy, vec2(0.06711056, 0.00583715))));
    for (int v38 = 0; v38 < v11; v38++) {
        vec3 v39 = f2(v32 + v27 * mix(v35, v36, (float(v38) + v37) / float(v11)));
        vec4 v40 = v0 * vec4(v39, 1.0);
        if (v40.w <= 1e-3) continue;
        vec2 v41 = v40.xy / v40.w;
        if (abs(v41.x) >= 1.0 || abs(v41.y) >= 1.0) continue;
        ivec2 v42 = ivec2((v41 * 0.5 + 0.5) * vec2(v23));
        float v43 = -v39.z;
        float v44 = -f0(v42).z;
        if (v44 < v22) continue;
        float v45 = f3(v39);
        float v46 = (v43 - v44) * v45;
        if (v46 > 0.05 + 0.005 * v43 * v45 && v46 < v12) return 0.0;
    }
    return 1.0;
}

float f5(vec3 v32, vec3 v47, vec3 v48, vec3 v49, vec3 v50, vec3 v51, float v52, float v53, bool v54) {
    float v55 = length(v49);
    float v56 = length(v50);
    float v57 = length(v51);
    vec3 v58 = v49 / v55;
    vec3 v59 = v50 / v56;
    vec3 v60 = v51 / v57;
    int v61 = int(v53 + 0.5);
    vec3 v62 = v32 - v48;
    float v63 = dot(v62, v60);
    float v64 = clamp(v63, -v52, v52);
    vec3 v65 = vec3(dot(v62, v58) / v55, dot(v62, v59) / v56, (v63 - v64) / v57);
    float v66 = length(v65);
    if (v66 >= 1.0) return 0.0;
    float v67 = 1.0;
    if (v61 < 60) {
        float v68 = v66 > 1e-4 ? -v65.y / v66 : 1.0;
        float v69 = cos(float(v61) * 3.0 * 0.0174532925);
        v67 = smoothstep(v69 - 0.08, v69 + 0.08, v68);
    }
    if (v67 <= 0.0) return 0.0;
    float v70 = 1.0 - smoothstep(0.0, 1.0, v66);
    vec3 v71 = v48 + v60 * v64;
    vec3 v27 = v71 - v32;
    float v72 = length(v27);
    float v73 = v72 > 1e-3 ? 0.35 + 0.65 * max(dot(v47, v27 / v72), 0.0) : 1.0;
    float v31 = v67 * v70 * v73;
    if (v54 && v31 > 0.0) v31 *= f4(v32, v71);
    return v31;
}

float f6(vec3 v32, vec3 v47, vec3 v48, vec3 v49, vec3 v50, vec3 v51, float v74, float v75, bool v54) {
    float v76 = dot(v49, v49);
    float v77 = dot(v50, v50);
    float v78 = dot(v51, v51);
    vec3 v79 = v49 * inversesqrt(v76);
    float v80 = 0.0;
    for (int v45 = 0; v45 < 2; v45++) {
        vec3 v68 = v48 + v79 * ((v45 == 0 ? -0.5 : 0.5) * v74);
        vec3 v62 = v32 - v68;
        float v81 = dot(v62, v49) / v76;
        float v82 = dot(v62, v50) / v77;
        float v63 = dot(v62, v51) / v78;
        if (abs(v81) > 1.0 || abs(v82) > 1.0 || abs(v63) > 1.0) continue;
        float v83 = v63 * 0.5 + 0.5;
        float v66 = length(vec2(v81, v82)) / max(mix(v75, 1.0, v83), 1e-3);
        if (v66 > 1.0) continue;
        float v84 = 1.0 - smoothstep(0.45, 1.0, v66);
        float v85 = smoothstep(0.0, 0.08, v83) * (1.0 - smoothstep(0.5, 1.0, v83));
        vec3 v86 = normalize(v68 - v51 - v32);
        float v31 = v84 * v85 * (0.5 + 0.5 * max(dot(v47, v86), 0.0));
        if (v54 && v31 > 0.0) v31 *= f4(v32, v68 - v51);
        v80 += v31;
    }
    return v80;
}

float f8(int v38) {
    uint v133 = uint(v38) * 1664525u + 1013904223u;
    v133 ^= v133 >> 16u;
    v133 *= 73244475u;
    v133 ^= v133 >> 15u;
    return float(v133 & 65535u) / 65535.0;
}

float f9(float v81, int v134, int v135) {
    float v63 = v81 * float(v134);
    float v68 = floor(v63);
    float v31 = v63 - v68;
    v31 = v31 * v31 * (3.0 - 2.0 * v31);
    int v38 = int(v68);
    if (v38 >= v134) v38 -= v134;
    int v45 = v38 + 1 >= v134 ? 0 : v38 + 1;
    return mix(f8(v38 + v135), f8(v45 + v135), v31);
}

float f10(vec2 v62, vec2 v87, float v136, float v34) {
    float v37 = clamp(1.0 - abs(dot(v62, v87)) / v34, 0.0, 1.0);
    return exp(-abs(v62.x * v87.y - v62.y * v87.x) / v136) * v37 * v37;
}

vec3 f7(vec3 v86, vec3 v87, float v88, float v89, vec3 v90, float v91) {
    vec3 v92 = f2(v86);
    float v72 = -v92.z;
    if (v72 < 0.1) return vec3(0.0);
    vec4 v40 = v0 * vec4(v92, 1.0);
    if (v40.w <= 1e-3) return vec3(0.0);
    vec2 v93 = (v40.xy / v40.w * 0.5 + 0.5) * vec2(v23);
    float v137 = v0[1][1] * 0.5 * float(v23.y) / v72;
    float v94 = clamp(v89 * v137 + v19 * float(v23.y) * sqrt(v91), v17, v18 * float(v23.y));
    vec2 v138 = gl_FragCoord.xy - v93;
    float v27 = length(v138);
    if (v27 >= v94) return vec3(0.0);
    float v95 = smoothstep(v88, v88 + 0.6, dot(v87, normalize(v24 - v86)));
    if (v95 <= 0.0) return vec3(0.0);
    float v45 = clamp(0.15 * v137, 1.0, 0.03 * float(v23.y));
    float v96 = f3(v92);
    float v97 = (v20 + 0.01 * v72 * v96) / v96;
    vec2 v98 = vec2(0.0);
    for (int v38 = 0; v38 < 5; v38++) {
        vec2 v99 = v38 == 0 ? vec2(0.0) : (v38 == 1 ? vec2(v45, 0.0) : (v38 == 2 ? vec2(-v45, 0.0) : (v38 == 3 ? vec2(0.0, v45) : vec2(0.0, -v45))));
        vec2 v62 = v93 + v99;
        if (v62.x < 0.0 || v62.y < 0.0 || v62.x >= float(v23.x) || v62.y >= float(v23.y)) continue;
        float v44 = -f0(ivec2(v62)).z;
        if (v44 < v22) v98.y += 0.2;
        else if (v44 > v72 - v97) v98.x += 0.2;
    }
    float v139 = v98.y > 0.0 && v98.y < 0.9 ? v98.x / (1.0 - v98.y) : v98.x;
    if (v139 <= 0.0) return vec3(0.0);
    float v83 = v27 / v94;
    float v100 = (1.0 - v83 * v83) * (1.0 - v83 * v83);
    float v101 = exp(-v83 * v83 * 90.0);
    float v102 = v100 / (1.0 + 22.0 * v83 * v83);
    float v81 = v27 < 0.5 ? 0.0 : fract(atan(v138.y, v138.x) * 0.1591549431 + 0.5);
    float v140 = f9(v81, 83, 64);
    float v141 = smoothstep(0.45, 0.85, 0.55 * f9(v81, 29, 0) + 0.45 * v140);
    float v142 = v141 * exp(-1.7 * v83 / (0.35 + 0.65 * f9(v81, 17, 200))) * v100;
    float v143 = smoothstep(0.3, 0.6, min(v90.r, min(v90.g, v90.b)) / max(max(v90.r, max(v90.g, v90.b)), 0.001));
    float v144 = 0.0;
    if (v143 > 0.0) {
        v144 = 0.55 * f10(v138, vec2(1.0, 0.0), 0.010 * v94 + 0.5, v94)
             + 0.28 * f10(v138, vec2(0.469471563, 0.882947593), 0.008 * v94 + 0.4, 0.6 * v94)
             + 0.28 * f10(v138, vec2(-0.469471563, 0.882947593), 0.008 * v94 + 0.4, 0.6 * v94);
    }
    vec3 v145 = (vec3(v83) - vec3(0.66, 0.60, 0.54)) / 0.12;
    v145 = exp(-v145 * v145) * ((0.35 + 0.65 * v140) * v100 * 0.10);
    vec3 v146 = mix(v90, vec3(1.0), mix(0.6, 0.85, v143) * v101);
    float v147 = 0.95 * v101 + 0.75 * v102 + 0.6 * v142 + v144 * v143;
    return (v146 * v147 + v90 * v145) * (v91 * v95 * v139);
}

void main() {
    ivec2 v103 = ivec2(gl_FragCoord.xy);
    v23 = textureSize(DepthSampler, 0);
    v148 = float(v4.z) * 0.001;
    v149 = int(ceil(1.0 / v148 - 0.001));
    v24 = v3[3].xyz;
    v25 = mat3(v3);

    float v104 = texelFetch(DepthSampler, v103, 0).r;
    vec3 v105 = vec3(0.0, 0.0, -1.0);
    bool v106 = false;

    if ((v4.y & 2) != 0 ? v104 > 0.0 : v104 < 1.0) {
        v105 = f0(v103);

        if (-v105.z < v22) discard;
        v106 = true;
    }
    vec3 v32 = f1(v105);
    vec3 v47 = vec3(0.0, 1.0, 0.0);
    vec4 v107 = texelFetch(SceneSampler, v103, 0);
    int v108 = min(v4.x, v6);
    bool v109 = false;

    vec3 v110 = vec3(0.0);
    vec3 v111 = vec3(0.0);
    for (int v38 = 0; v38 < v108; v38++) {
        int v112 = v38 * 5;
        vec4 v113 = v5[v112];
        vec4 v114 = v5[v112 + 1];
        vec4 v115 = v5[v112 + 2];
        vec4 v116 = v5[v112 + 3];
        vec4 v117 = v5[v112 + 4];
        vec3 v48 = v113.xyz;
        float v91 = v113.w;
        vec3 v49 = v114.xyz;
        vec3 v50 = v115.xyz;
        vec3 v51 = v116.xyz;
        int v118 = int(v116.w + 0.5);
        bool v119 = (v118 & 1) != 0;
        bool v54 = (v118 & 2) != 0;
        vec3 v90 = v117.xyz;

        if (v106 && distance(v32, v48) < v117.w) {
            if (!v109) {
                vec3 v120 = f0(v103 + ivec2(v149, 0));
                vec3 v121 = f0(v103 - ivec2(v149, 0));
                vec3 v122 = f0(v103 + ivec2(0, v149));
                vec3 v123 = f0(v103 - ivec2(0, v149));

                bool v124 = v103.x < v149 || (v103.x < v23.x - v149 && abs(v120.z - v105.z) < abs(v105.z - v121.z));
                bool v125 = v103.y < v149 || (v103.y < v23.y - v149 && abs(v122.z - v105.z) < abs(v105.z - v123.z));

                vec3 v126 = v25 * (v124 ? v120 - v105 : v105 - v121);
                vec3 v127 = v25 * (v125 ? v122 - v105 : v105 - v123);
                v47 = cross(v126, v127);
                float v128 = length(v47);
                v47 = v128 > 1e-9 ? v47 / v128 : normalize(v24 - v32);
                if (dot(v47, v32 - v24) > 0.0) v47 = -v47;
                v109 = true;
            }
            float v31 = v119 ? f5(v32, v47, v48, v49, v50, v51, v114.w, v115.w, v54)
                             : f6(v32, v47, v48, v49, v50, v51, v114.w, v115.w, v54);
            v110 += v90 * (v31 * v91);
        }

        if (v119) {
            if (v114.w <= 0.0) {
                int v61 = int(v115.w + 0.5);
                float v88 = v61 >= 60 ? -3.0 : cos(float(v61) * 3.0 * 0.0174532925) - 0.5;
                v111 += f7(v48, -normalize(v50), v88, v16, v90, v91);
            }
        } else {
            float v74 = v114.w;
            vec3 v79 = normalize(v49);
            vec3 v60 = normalize(v51);
            float v129 = v21 + (1.0 - v21) * v91;
            float v130 = v15 * (v90.b > 0.3 * v90.r ? 1.0 : 0.85) * (0.55 + 0.45 * v129);
            v111 += f7(v48 - v51 - v79 * (0.5 * v74), v60, 0.05, v130, v90, v129);
            v111 += f7(v48 - v51 + v79 * (0.5 * v74), v60, 0.05, v130, v90, v129);
        }
    }

    v111 = min(v111, vec3(1.0));
    bool v131 = max(max(v110.r, v110.g), v110.b) > 0.0;
    if (!v131 && max(max(v111.r, v111.g), v111.b) <= 0.0) discard;
    vec3 v132 = v107.rgb;
    if (v131) {
        v132 = v107.rgb + v110 * (v7 * v107.rgb * v10 + v8);
        v132 = min(v132, max(v107.rgb, vec3(v9)));
    }
    fragColor = vec4(vec3(1.0) - (vec3(1.0) - v132) * (vec3(1.0) - v111), v107.a);
}
