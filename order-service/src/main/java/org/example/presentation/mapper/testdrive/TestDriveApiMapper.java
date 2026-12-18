package org.example.presentation.mapper.testdrive;

import org.example.domain.model.testdrive.TestDriveRequest;
import org.example.presentation.controllers.testdrive.TestDriveServiceDto;
import org.modelmapper.Converter;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
public class TestDriveApiMapper {

    private final ModelMapper modelMapper;

    public TestDriveApiMapper(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;

        Converter<TestDriveRequest, TestDriveServiceDto.TestDriveResponse> testDriveConverter = ctx -> {
            TestDriveRequest s = ctx.getSource();
            return new TestDriveServiceDto.TestDriveResponse(
                    s.getId(), s.getClient().getId(), s.getClient().getName(),
                    s.getCarId(),
                    s.getDateTime()
            );
        };

        modelMapper.addConverter(testDriveConverter, TestDriveRequest.class, TestDriveServiceDto.TestDriveResponse.class);
    }

    public TestDriveServiceDto.TestDriveResponse toResponse(TestDriveRequest request) {
        return modelMapper.map(request, TestDriveServiceDto.TestDriveResponse.class);
    }
}
