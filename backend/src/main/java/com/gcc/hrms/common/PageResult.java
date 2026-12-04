package com.gcc.hrms.common;

import java.util.List;

public record PageResult<T>(List<T> items, long total, long page, long size) {
}
