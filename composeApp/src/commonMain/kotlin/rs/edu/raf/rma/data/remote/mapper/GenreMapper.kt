package rs.edu.raf.rma.data.remote.mapper

import rs.edu.raf.rma.data.remote.dto.GenreDto
import rs.edu.raf.rma.data.model.Genre


fun GenreDto.toDomain(): Genre {
    return Genre(
        id = id,
        name = name
    )
}