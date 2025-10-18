package ru.orders.exchange.transactional;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.orders.exchange.exception.ImageNotFoundException;
import ru.orders.exchange.model.Image;
import ru.orders.exchange.repository.ImageRepository;

@RequiredArgsConstructor
@Service
public class ImageTransactionalService implements TransactionalService<Image> {
    private final ImageRepository imageRepository;

    @Transactional(readOnly = true)
    @Override
    public Image findById(Long imageId) {
        return imageRepository.findById(imageId).orElseThrow(() -> new ImageNotFoundException(imageId));
    }


    @Transactional(readOnly = true)
    public Image findByItemChatIdAndItemCount(Long imageId,Integer count) {
        return imageRepository.findByItemChatIdAndItemCount(imageId,count);
    }

    @Transactional
    @Override
    public Image save(Image image) {
        return imageRepository.save(image);
    }

    @Transactional
    @Override
    public void deleteById(Long imageId) {
        imageRepository.deleteById(imageId);
    }
}
